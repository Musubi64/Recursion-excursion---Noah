import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/** Complete supplied file reader and build checks. Use without changes.
 * Complete the TODO tasks in MapDriver, not in this class.
 * This class provides lines; the student code finds, creates and connects the nodes.
 */
public class MAP {
    private final String sourceName;
    private final String sourceText;
    private String[] lines = new String[16];
    private int lineCount = 0;
    private int position = 0;
    private Node[] nodes = new Node[16];
    private int nodeCount = 0;

    public MAP(String filename) throws FileNotFoundException {
        sourceName = filename;
        StringBuilder original = new StringBuilder();
        String[] names = new String[16];
        int nameCount = 0;
        try (Scanner file = new Scanner(new File(filename), "UTF-8")) {
            int lineNumber = 0;
            while (file.hasNextLine()) {
                String rawLine = file.nextLine();
                original.append(rawLine).append("\n");
                String line = rawLine.trim();
                lineNumber++;
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                if (parts.length != 3 || !parts[1].equals("<->")
                        || !parts[0].matches("[A-Za-z0-9_-]+")
                        || !parts[2].matches("[A-Za-z0-9_-]+")
                        || parts[0].equals(parts[2]))
                    throw new IllegalArgumentException(filename + ":" + lineNumber
                        + ": expected two different names: A <-> B");
                // Reachable-line rule: after the first line, each line names a region from an earlier line.
                boolean firstKnown = contains(names, nameCount, parts[0]);
                boolean secondKnown = contains(names, nameCount, parts[2]);
                if (lineCount > 0 && !firstKnown && !secondKnown)
                    throw new IllegalArgumentException(filename + ":" + lineNumber + ": " + line
                        + " does not include a region from an earlier line. Move it after a line that names "
                        + parts[0] + " or " + parts[2] + ".");
                if (nameCount + 2 > names.length)
                    names = java.util.Arrays.copyOf(names, names.length * 2);
                if (!firstKnown) names[nameCount++] = parts[0];
                if (!secondKnown) names[nameCount++] = parts[2];
                if (lineCount == lines.length)
                    lines = java.util.Arrays.copyOf(lines, lines.length * 2);
                lines[lineCount++] = line;
            }
        }
        sourceText = original.toString();
        if (lineCount == 0) throw new IllegalArgumentException(filename + ": no connections found.");
    }
    private static boolean contains(String[] names, int count, String name) {
        for (int i = 0; i < count; i++) if (names[i].equals(name)) return true;
        return false;
    }
    public boolean hasNext() { return position < lineCount; }
    public String next() {
        if (!hasNext()) throw new java.util.NoSuchElementException("No more connection lines.");
        return lines[position++];
    }
    public String getSourceName() { return sourceName; }
    public String getSourceText() { return sourceText; }
    // Support methods for the viewer and tests. Students need not use these.
    // validateBuild fills this list with the nodes reachable from the student's start node.
    public int getNodeCount() { return nodeCount; }
    public Node getNode(int index) {
        if (index < 0 || index >= nodeCount) throw new IndexOutOfBoundsException(index);
        return nodes[index];
    }
    /** Supplied checks. These inspect the student-built objects; they do not add nodes or edges. */
    public void validateBuild(Node start) {
        if (start == null)
            throw new IllegalStateException("Build is incomplete: build returned null. Complete MapDriver.build.");
        if (hasNext()) throw new IllegalStateException("Build is incomplete: unread connection lines remain.");
        collectFrom(start);
        for (int i = 0; i < nodeCount; i++) {
            if (nodes[i].isVisited())
                throw new IllegalStateException("Visit mark remains on " + nodes[i].getName()
                    + ". Call clearVisited after each search.");
            for (int j = i + 1; j < nodeCount; j++)
                if (nodes[i].getName().equals(nodes[j].getName()))
                    throw new IllegalStateException("Two Node objects are named " + nodes[i].getName()
                        + ". Search the map before you create a node.");
        }
        for (int i = 0; i < lineCount; i++) {
            String[] parts = lines[i].split("\\s+");
            Node a = findNode(parts[0]), b = findNode(parts[2]);
            if (a == null || b == null)
                throw new IllegalStateException("Missing connection: " + lines[i] + ". "
                    + (a == null ? parts[0] : parts[2]) + " is not reachable from the start node."
                    + " Check the searches and the connection in TODO 4.");
            if (!hasNeighbor(a, b) || !hasNeighbor(b, a))
                throw new IllegalStateException("Missing connection: " + lines[i]
                    + ". Complete TODO 4 in MapDriver.build.");
        }
        for (int i = 0; i < nodeCount; i++) {
            Node a = nodes[i];
            boolean namedInFile = false;
            for (int j = 0; j < lineCount; j++) {
                String[] parts = lines[j].split("\\s+");
                if (a.getName().equals(parts[0]) || a.getName().equals(parts[2])) namedInFile = true;
            }
            if (!namedInFile) throw new IllegalStateException("Extra node: " + a.getName());
            for (int j = 0; j < a.getNeighborCount(); j++) {
                Node b = a.getNeighbor(j);
                if (!expectedEdge(a.getName(), b.getName()))
                    throw new IllegalStateException("Extra connection: " + a.getName() + " <-> " + b.getName());
            }
        }
    }
    /** Supplied final check, after validateBuild has collected the actual graph. */
    public void validateColoring(int limit) {
        for (int i = 0; i < nodeCount; i++) {
            Node node = nodes[i];
            if (node.getColor() < 1 || node.getColor() > limit)
                throw new IllegalStateException(node.getName() + " is not colored from 1 through " + limit + ".");
            for (int j = 0; j < node.getNeighborCount(); j++)
                if (node.getColor() == node.getNeighbor(j).getColor())
                    throw new IllegalStateException("Color conflict: " + node.getName()
                        + " <-> " + node.getNeighbor(j).getName());
        }
    }

    /** Lists every object reachable from start. Uses its own list, not the visit marks. */
    private void collectFrom(Node start) {
        nodeCount = 0;
        add(start);
        for (int i = 0; i < nodeCount; i++) {
            Node a = nodes[i];
            for (int j = 0; j < a.getNeighborCount(); j++) {
                Node b = a.getNeighbor(j);
                boolean seen = false;
                for (int k = 0; k < nodeCount; k++) if (nodes[k] == b) seen = true;
                if (!seen) add(b);
            }
        }
    }
    private void add(Node node) {
        if (nodeCount == nodes.length)
            nodes = java.util.Arrays.copyOf(nodes, nodes.length * 2);
        nodes[nodeCount++] = node;
    }
    private Node findNode(String name) {
        for (int i = 0; i < nodeCount; i++) if (nodes[i].getName().equals(name)) return nodes[i];
        return null;
    }
    private static boolean hasNeighbor(Node a, Node b) {
        for (int i = 0; i < a.getNeighborCount(); i++) if (a.getNeighbor(i) == b) return true;
        return false;
    }
    private boolean expectedEdge(String a, String b) {
        for (int i = 0; i < lineCount; i++) {
            String[] parts = lines[i].split("\\s+");
            if ((a.equals(parts[0]) && b.equals(parts[2]))
                || (a.equals(parts[2]) && b.equals(parts[0]))) return true;
        }
        return false;
    }
}
