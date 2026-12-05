import java.util.*;

public class BellmanFord {

    public static final double INF = Double.POSITIVE_INFINITY;

    public record Result(
            Map<String, Double> distances,
            Map<String, String> previous,
            boolean hasNegativeCycle,
            String source
    ) {}

    public static Result bellmanFord(Graph graph, String start) {

        if (!graph.containsVertex(start)) {
            throw new IllegalArgumentException(
                    "Starting vertex does not exist."
            );
        }

        Set<String> vertices = graph.getVertices();
        List<Graph.Edge> edges = graph.getEdges();

        Map<String, Double> distances = new LinkedHashMap<>();
        Map<String, String> previous = new LinkedHashMap<>();

        for (String vertex : vertices) {
            distances.put(vertex, INF);
            previous.put(vertex, null);
        }

        distances.put(start, 0.0);

        // Relax all edges V - 1 times.
        for (int i = 0; i < vertices.size() - 1; i++) {

            boolean updated = false;

            for (Graph.Edge edge : edges) {

                double sourceDistance = distances.get(edge.source);

                if (sourceDistance == INF) {
                    continue;
                }

                double newDistance = sourceDistance + edge.weight;

                if (newDistance < distances.get(edge.destination)) {

                    distances.put(edge.destination, newDistance);
                    previous.put(edge.destination, edge.source);

                    updated = true;
                }
            }

            // Stop early if no distances change.
            if (!updated) {
                break;
            }
        }

        // Detect reachable negative-weight cycles.
        for (Graph.Edge edge : edges) {

            double sourceDistance = distances.get(edge.source);

            if (sourceDistance != INF &&
                    sourceDistance + edge.weight
                            < distances.get(edge.destination)) {

                return new Result(distances, previous, true, start);
            }
        }

        return new Result(distances, previous, false, start);
    }

    public static List<String> reconstructPath(
            Result result, String start, String destination) {

        if (result.hasNegativeCycle()) {
            throw new IllegalStateException(
                    "A reachable negative cycle was detected."
            );
        }

        // Validate the original source vertex.
        if (!Objects.equals(result.source(), start) ||
                !result.distances().containsKey(destination) ||
                result.distances().get(destination) == INF) {

            return Collections.emptyList();
        }

        List<String> path = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        String current = destination;

        while (current != null && visited.add(current)) {

            path.add(current);

            if (current.equals(start)) {
                Collections.reverse(path);
                return path;
            }

            current = result.previous().get(current);
        }

        return Collections.emptyList();
    }
}