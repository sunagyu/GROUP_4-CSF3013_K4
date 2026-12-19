import java.util.ArrayList;
import java.util.List;

public class GraphNode {

    public enum NodeType {
        USER,
        BOOK,
        CATEGORY
    }

    private String id;
    private String name;
    private NodeType type;
    private List<String> neighbors;

    public GraphNode(String id, String name, NodeType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.neighbors = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public NodeType getType() {
        return type;
    }

    public List<String> getNeighbors() {
        return neighbors;
    }

    public void addNeighbor(String neighborId) {
        if (!neighbors.contains(neighborId)) {
            neighbors.add(neighborId);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", id, name, type);
    }
}
