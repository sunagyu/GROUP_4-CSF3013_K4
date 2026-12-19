import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class UndirectedGraph {
    private Map<String, GraphNode> nodes;

    public UndirectedGraph() {
        this.nodes = new LinkedHashMap<>();
    }

    // Adds vertex if not already present (putIfAbsent per Section 3.2.4)
    public void addNode(String id, String name, GraphNode.NodeType type) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty() || type == null) {
            return;
        }
        nodes.putIfAbsent(id.trim(), new GraphNode(id.trim(), name.trim(), type));
    }

    // Adds undirected edge between two existing vertices, ignoring self-loops
    public void addUndirectedEdge(String id1, String id2) {
        if (id1 == null || id2 == null || id1.equals(id2)) {
            return;
        }
        GraphNode node1 = nodes.get(id1);
        GraphNode node2 = nodes.get(id2);
        if (node1 != null && node2 != null) {
            node1.addNeighbor(id2);
            node2.addNeighbor(id1);
        }
    }

    public GraphNode getNode(String id) {
        return nodes.get(id);
    }

    public boolean containsNode(String id) {
        return nodes.containsKey(id);
    }

    public Collection<GraphNode> getAllNodes() {
        return nodes.values();
    }

    public void displayGraph() {
        if (nodes.isEmpty()) {
            System.out.println("Recommendation graph is empty.");
            return;
        }
        for (GraphNode node : nodes.values()) {
            System.out.println(node + " -> Neighbors: " + node.getNeighbors());
        }
    }
}
