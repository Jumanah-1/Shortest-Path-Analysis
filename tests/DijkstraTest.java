import java.util.*;

public class DijkstraTest {

    private static int passed = 0;

    private static void check(boolean condition, String name) {

        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASSED: " + name);
    }

    private static void expectError(Runnable action, String name) {

        try {
            action.run();
        } catch (IllegalArgumentException e) {
            check(true, name);
            return;
        }

        check(false, name);
    }

    public static void main(String[] args) {

        Graph graph = new Graph();

        graph.addEdge("A", "B", 4);
        graph.addEdge("A", "C", 1);
        graph.addEdge("C", "B", 2);
        graph.addEdge("B", "D", 1);
        graph.addEdge("C", "D", 5);
        graph.addVertex("E");

        Dijkstra.Result result = Dijkstra.dijkstra(graph, "A");

        // Test 1: Shortest distances
        check(
            result.distances.get("A") == 0.0 &&
            result.distances.get("B") == 3.0 &&
            result.distances.get("C") == 1.0 &&
            result.distances.get("D") == 4.0,
            "Shortest distances"
        );

        // Test 2: Path reconstruction
        check(
            Dijkstra.reconstructPath(result, "A", "D")
                .equals(Arrays.asList("A", "C", "B", "D")),
            "Path reconstruction"
        );

        // Test 3: Unreachable vertex
        check(
            Double.isInfinite(result.distances.get("E")) &&
            Dijkstra.reconstructPath(result, "A", "E").isEmpty(),
            "Unreachable vertex"
        );

        // Test 4: Negative weights
        Graph negative = new Graph();
        negative.addEdge("A", "B", -5);

        expectError(
            () -> Dijkstra.dijkstra(negative, "A"),
            "Negative weights"
        );

        // Test 5: Invalid starting vertex
        expectError(
            () -> Dijkstra.dijkstra(graph, "X"),
            "Invalid starting vertex"
        );

        // Test 6: Start equals destination
        check(
            Dijkstra.reconstructPath(result, "A", "A")
                .equals(Collections.singletonList("A")),
            "Start equals destination"
        );

        // Test 7: Zero-weight edges
        Graph zero = new Graph();
        zero.addEdge("A", "B", 0);

        check(
            Dijkstra.dijkstra(zero, "A").distances.get("B") == 0.0,
            "Zero-weight edges"
        );

        // Test 8: Undirected graph
        Graph undirected = new Graph(false);
        undirected.addEdge("A", "B", 3);

        check(
            Dijkstra.dijkstra(undirected, "B").distances.get("A") == 3.0,
            "Undirected graph"
        );

        // Test 9: Distance update
        Graph update = new Graph();

        update.addEdge("A", "B", 10);
        update.addEdge("A", "C", 2);
        update.addEdge("C", "B", 1);

        check(
            Dijkstra.dijkstra(update, "A").distances.get("B") == 3.0,
            "Distance update"
        );

        // Test 10: Equal-cost paths
        Graph equal = new Graph();

        equal.addEdge("A", "B", 2);
        equal.addEdge("A", "C", 2);
        equal.addEdge("B", "D", 3);
        equal.addEdge("C", "D", 3);

        Dijkstra.Result equalResult = Dijkstra.dijkstra(equal, "A");

        List<String> equalPath = Dijkstra.reconstructPath(
            equalResult, "A", "D"
        );

        check(
            equalResult.distances.get("D") == 5.0 &&
            (equalPath.equals(Arrays.asList("A", "B", "D")) ||
             equalPath.equals(Arrays.asList("A", "C", "D"))),
            "Equal-cost paths"
        );

        // Test 11: Empty graph
        Graph empty = new Graph();

        expectError(
            () -> Dijkstra.dijkstra(empty, "A"),
            "Empty graph"
        );

        // Test 12: Invalid path source
        testInvalidPathSource();

        System.out.println(
            "\nTotal: " + passed + "/12 tests passed."
        );
    }

    private static void testInvalidPathSource() {

        Graph graph = new Graph(true);

        graph.addEdge("A", "B", 2);
        graph.addEdge("B", "C", 3);

        Dijkstra.Result result = Dijkstra.dijkstra(graph, "A");

        List<String> path = Dijkstra.reconstructPath(
            result, "B", "C"
        );

        check(path.isEmpty(), "Invalid path source");
    }
}