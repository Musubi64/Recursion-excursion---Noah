#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
elif [ -x /opt/homebrew/opt/openjdk/bin/javac ] && [ "$(uname -s)" = "Darwin" ]; then
    export PATH="/opt/homebrew/opt/openjdk/bin:$PATH"
fi
case "${1:-}" in
    view)
        viewer_port="${MAP_VIEW_PORT:-8000}"
        echo "Open http://localhost:$viewer_port/graph.html (Codespaces: open forwarded port $viewer_port)."
        exec python3 -m http.server "$viewer_port" --bind 0.0.0.0 --directory viewer
        ;;
    test)
        if [ "$#" -ne 1 ]; then
            echo "Run the full test suite with ./run.sh test (no extra arguments)." >&2
            exit 1
        fi
        ;;
    build|four)
        if [ "$#" -ne 2 ]; then
            echo "Use ./run.sh $1 maps/practice.txt." >&2
            exit 1
        fi
        ;;
    *) echo "Use ./run.sh test, build FILE, four FILE, or view." >&2; exit 1 ;;
esac
mkdir -p out
javac -g --release 17 -encoding UTF-8 -d out src/*.java
case "$1" in
    test) exec java -cp out CheckpointTests ;;
    build|four)
        exec java -cp out MapDriver "$@"
        ;;
esac
