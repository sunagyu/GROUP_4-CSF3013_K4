import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class RecommendationService {
    private UndirectedGraph graph;

    public RecommendationService() {
        this.graph = new UndirectedGraph();
    }

    public UndirectedGraph getGraph() {
        return graph;
    }

    // Links BOOK vertex to CATEGORY vertex when books are added to inventory
    public void registerBook(Book book) {
        if (book == null) {
            return;
        }
        String bookVertexId = "B" + book.getBookId();
        String categoryVertexId = "C_" + book.getCategory().trim().toUpperCase().replaceAll("\\s+", "_");

        graph.addNode(bookVertexId, book.getTitle(), GraphNode.NodeType.BOOK);
        graph.addNode(categoryVertexId, book.getCategory(), GraphNode.NodeType.CATEGORY);
        graph.addUndirectedEdge(bookVertexId, categoryVertexId);
    }

    // Links USER <-> BOOK and BOOK <-> CATEGORY upon borrowing
    public void recordBorrowing(String userId, String userName, Book book) {
        if (userId == null || userId.trim().isEmpty() || book == null) {
            return;
        }
        String cleanUserId = userId.trim();
        String cleanUserName = (userName == null || userName.trim().isEmpty()) ? cleanUserId : userName.trim();
        String bookVertexId = "B" + book.getBookId();

        graph.addNode(cleanUserId, cleanUserName, GraphNode.NodeType.USER);
        registerBook(book);
        graph.addUndirectedEdge(cleanUserId, bookVertexId);
    }

    // Dynamic BFS Book Recommendation (matches Section 3.2.4 & 3.3.4)
    public List<GraphNode> recommendBooksBFS(String startUserId, int maxResults) {
        List<GraphNode> recommendations = new ArrayList<>();

        if (startUserId == null || startUserId.trim().isEmpty() || maxResults <= 0) {
            return recommendations;
        }

        GraphNode startNode = graph.getNode(startUserId.trim());
        if (startNode == null || startNode.getType() != GraphNode.NodeType.USER) {
            return recommendations;
        }

        // Collect BOOK vertices already borrowed by startUserId
        Set<String> borrowedBooks = new HashSet<>();
        for (String neighborId : startNode.getNeighbors()) {
            GraphNode neighbor = graph.getNode(neighborId);
            if (neighbor != null && neighbor.getType() == GraphNode.NodeType.BOOK) {
                borrowedBooks.add(neighborId);
            }
        }

        // BFS traversal using FIFO Queue & visited Set
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        Map<String, Integer> candidateScores = new HashMap<>();

        visited.add(startNode.getId());
        queue.add(startNode.getId());

        while (!queue.isEmpty()) {
            String currId = queue.poll();
            GraphNode currNode = graph.getNode(currId);
            if (currNode == null) {
                continue;
            }

            for (String neighborId : currNode.getNeighbors()) {
                GraphNode neighbor = graph.getNode(neighborId);
                if (neighbor == null) {
                    continue;
                }

                // Count connection paths to unborrowed BOOK vertices
                if (neighbor.getType() == GraphNode.NodeType.BOOK
                        && !borrowedBooks.contains(neighborId)
                        && !currId.equals(startNode.getId())) {
                    candidateScores.put(neighborId, candidateScores.getOrDefault(neighborId, 0) + 1);
                }

                if (!visited.contains(neighborId)) {
                    visited.add(neighborId);
                    queue.add(neighborId);
                }
            }
        }

        // Sort candidate books by connection score descending, then ID ascending
        List<String> rankedIds = new ArrayList<>(candidateScores.keySet());
        rankedIds.sort((id1, id2) -> {
            int scoreCompare = Integer.compare(candidateScores.get(id2), candidateScores.get(id1));
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            return id1.compareTo(id2);
        });

        for (int i = 0; i < Math.min(maxResults, rankedIds.size()); i++) {
            recommendations.add(graph.getNode(rankedIds.get(i)));
        }

        return recommendations;
    }
}
