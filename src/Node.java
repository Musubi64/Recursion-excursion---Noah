/** Supplied. One implementation of a region and its shared borders. */
public class Node {
    private final String name;
    private int color = 0;
    private boolean visited = false;
    private Node[] neighbors = new Node[4];
    private int neighborCount = 0;

    public Node(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]+"))
            throw new IllegalArgumentException("Use letters, digits, _ or - in a node name.");
        this.name = name;
    }
    public String getName() { return name; }
    public int getColor() { return color; }
    public void setColor(int color) {
        if (color < 0 || color > 4) throw new IllegalArgumentException("Color must be 0 through 4.");
        this.color = color;
    }
    public boolean isVisited() { return visited; }
    public void setVisited(boolean visited) { this.visited = visited; }
    public int getNeighborCount() { return neighborCount; }
    public Node getNeighbor(int index) {
        if (index < 0 || index >= neighborCount) throw new IndexOutOfBoundsException(index);
        return neighbors[index];
    }
    /** One call adds both directions. Repeated connections have no effect. */
    public void connect(Node other) {
        if (other == null || other == this)
            throw new IllegalArgumentException("Connect two different nodes.");
        addOneDirection(other);
        other.addOneDirection(this);
    }
    private void addOneDirection(Node other) {
        for (int i = 0; i < neighborCount; i++)
            if (neighbors[i] == other) return;
        if (neighborCount == neighbors.length)
            neighbors = java.util.Arrays.copyOf(neighbors, neighbors.length * 2);
        neighbors[neighborCount++] = other;
    }
}
