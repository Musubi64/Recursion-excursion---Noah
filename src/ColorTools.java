/** Supplied color cleanup. Students do not edit this class. */
public final class ColorTools {
    private ColorTools() { }
    public static void clearColors(Node start) {
        if (start == null) return;
        Node[] nodes = new Node[16];
        nodes[0] = start;
        int count = 1;
        for (int i = 0; i < count; i++) {
            Node current = nodes[i];
            current.setColor(0);
            for (int j = 0; j < current.getNeighborCount(); j++) {
                Node neighbor = current.getNeighbor(j);
                boolean seen = false;
                for (int k = 0; k < count; k++) if (nodes[k] == neighbor) seen = true;
                if (!seen) {
                    if (count == nodes.length)
                        nodes = java.util.Arrays.copyOf(nodes, count * 2);
                    nodes[count++] = neighbor;
                }
            }
        }
    }
}
