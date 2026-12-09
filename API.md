# Supplied code and student methods

`MAP.java`, `Node.java`, `ColorTools.java`, `CheckpointTests.java`, and the `viewer/` assets are supplied. Do not edit them. The file loop, starting-node reference and command-line driver are also supplied.

Complete the six numbered TODOs in `MapDriver.java` and `Solver.java`. TODOs 1 and 4 are inside `build`.

| Method | Contract |
|---|---|
| TODO 1: inside `MapDriver.build(map)` | Reads firstName and secondName from the current line. Skips `<->` without storing it. |
| TODO 2: `MapDriver.find(current, name)` | Returns the same named Node object reachable from current, or null. Stops at null or visited nodes. Marks before checking the name. |
| TODO 3: `MapDriver.clearVisited(current)` | Clears marks left by a search throughout the graph. Call with start. Preserves names, connections, and colors. |
| TODO 4: `MapDriver.build(map)` | Reuses existing nodes, creates missing nodes, and connects both names on each line. Clears marks after each search. Returns the supplied starting reference. |
| TODO 5: `MapDriver.printColors(current)` | Recursively prints each reachable region once as `name: color -> neighbors`, including color 0 and every actual neighbor name, separated by spaces. For no neighbors, end the line after `->`. Prints nothing for null. Preserves colors and connections. |
| TODO 6: `Solver.fourColor(start)` | Uses recursion to find a coloring with colors 1–4. Returns true with a valid coloring, or false when none exists. Preserves nodes and connections. |

Students choose the solver's helpers and traversal. Only `fourColor(Node start)` is required for this task.
The tests call that method and check its results, including repeated calls and a graph with no four-coloring.
Recursion is a code-review requirement. The tests do not require particular helper methods or visit-mark behavior.

The supplied loop uses `map.hasNext()`. In TODO 1, `map.next()` returns the next connection line and advances the reader. MAP does not build nodes or connections.

`Node` is one implementation of a region. Its storage is supplied code.

| Call | Result |
|---|---|
| `new Node(name)` | Creates a named node, color 0, visited false. |
| `node.getName()` | Returns its name. |
| `node.connect(other)` | Adds both directions. Repeated connections have no effect. |
| `node.getNeighborCount()` | Returns the number of neighbors. |
| `node.getNeighbor(i)` | Returns the neighbor at index i, starting at 0. |
| `node.getColor()` | Returns 0 for uncolored, otherwise 1 through 4. |
| `node.setColor(c)` | Changes its color. |
| `node.isVisited()` | Returns its visit mark. |
| `node.setVisited(value)` | Changes its visit mark. |

## Input files

Use the `.txt` extension. Each line has two different names and `<->`, separated by spaces or tabs. For example: `A <-> B`.

Each line after the first must include a region from an earlier line. Then a search from `start` can reach every region that is already on the map. MAP stops with the line number when a line breaks this rule. Move that line after a line that names one of its regions.

Names are case-sensitive. Use letters, digits, underscores or hyphens. Blank lines are permitted. Comments are not permitted. Duplicate and reversed connections have no extra effect. Each file must describe one connected graph with no isolated nodes.

Inside `build`, `Scanner connection = new Scanner(line);` reads one line. Read the first name, call `connection.next();` to skip `<->`, then read the second name. Index parsing is also permitted. MAP handles opening and checking the file.

`printColors` starts with clear visit marks. The supplied driver calls `clearVisited(start)` before and after printing. Any traversal order is valid.
Both `build` and `four` print colors. `build` prints zeroes; `four` prints the solver’s colors. Normal runs give no correctness report; the test suite retains its checks.
