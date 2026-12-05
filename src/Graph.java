import java.util.*;

public class Graph {

    public static class Edge {

        public final String source;
        public final String destination;
        public final double weight;

        public Edge(String source, String destination, double weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    private final Map<String, List<Edge>> adjacencyList;
    private final boolean directed;

    public Graph() {
        this(true);
    }

    public Graph(boolean directed) {
        this.directed = directed;
        this.adjacencyList = new LinkedHashMap<>();
    }

    public void addVertex(String vertex) {
        adjacencyList.putIfAbsent(vertex, new ArrayList<>());
    }

    public void addEdge(String source, String destination, double weight) {

        addVertex(source);
        addVertex(destination);

        adjacencyList.get(source).add(
                new Edge(source, destination, weight)
        );

        if (!directed) {
            adjacencyList.get(destination).add(
                    new Edge(destination, source, weight)
            );
        }
    }

    public List<Edge> getNeighbors(String vertex) {
        return new ArrayList<>(
                adjacencyList.getOrDefault(
                        vertex, Collections.emptyList()
                )
        );
    }

    public Set<String> getVertices() {
        return new LinkedHashSet<>(adjacencyList.keySet());
    }

    public List<Edge> getEdges() {

        List<Edge> edges = new ArrayList<>();

        for (List<Edge> neighbors : adjacencyList.values()) {
            edges.addAll(neighbors);
        }

        return edges;
    }

    public boolean containsVertex(String vertex) {
        return adjacencyList.containsKey(vertex);
    }

    public int getVertexCount() {
        return adjacencyList.size();
    }
}