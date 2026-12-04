import java.util.*;

public class Dijkstra {

    public static class Result {

        public final Map<String, Double> distances;
        public final Map<String, String> previous;
        public final String source;

        public Result(Map<String, Double> distances,
                      Map<String, String> previous,
                      String source) {

            this.distances = distances;
            this.previous = previous;
            this.source = source;
        }
    }

    private static class Node {

        String vertex;
        double distance;

        Node(String vertex, double distance) {
            this.vertex = vertex;
            this.distance = distance;
        }
    }

    public static Result dijkstra(Graph graph, String start) {

        Set<String> vertices = graph.getVertices();

        if (!vertices.contains(start)) {
            throw new IllegalArgumentException(
                "Starting vertex does not exist in the graph."
            );
        }

        // Dijkstra does not support negative weights.
        for (Graph.Edge edge : graph.getEdges()) {
            if (edge.weight < 0) {
                throw new IllegalArgumentException(
                    "Dijkstra cannot process negative weights."
                );
            }
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        for (String vertex : vertices) {
            distances.put(vertex, Double.POSITIVE_INFINITY);
            previous.put(vertex, null);
        }

        distances.put(start, 0.0);

        PriorityQueue<Node> queue = new PriorityQueue<>(
            Comparator.comparingDouble(node -> node.distance)
        );

        queue.add(new Node(start, 0.0));

        while (!queue.isEmpty()) {

            Node current = queue.poll();

            if (current.distance > distances.get(current.vertex)) {
                continue;
            }

            for (Graph.Edge edge : graph.getNeighbors(current.vertex)) {

                double newDistance = current.distance + edge.weight;

                if (newDistance < distances.get(edge.destination)) {

                    distances.put(edge.destination, newDistance);
                    previous.put(edge.destination, current.vertex);

                    queue.add(
                        new Node(edge.destination, newDistance)
                    );
                }
            }
        }

        return new Result(distances, previous, start);
    }

    // Path reconstruction with original source validation.
    public static List<String> reconstructPath(
            Result result,
            String start,
            String destination) {

        if (!Objects.equals(result.source, start)) {
            return Collections.emptyList();
        }

        return reconstructPath(
            result.previous, start, destination
        );
    }

    // Legacy method retained for backward compatibility.
    public static List<String> reconstructPath(
            Map<String, String> previous,
            String start,
            String destination) {

        if (!previous.containsKey(start) ||
            !previous.containsKey(destination)) {

            return Collections.emptyList();
        }

        List<String> path = new ArrayList<>();
        String current = destination;

        while (current != null) {

            path.add(current);

            if (current.equals(start)) {

                Collections.reverse(path);
                return path;
            }

            current = previous.get(current);
        }

        return Collections.emptyList();
    }
}