public class GraphTest {

    private static int passed = 0;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASSED: " + name);
    }

    public static void main(String[] args) {

        // Test 1: Directed graph
        Graph directed = new Graph(true);
        directed.addEdge("A", "B", 5);

        check(
            directed.getNeighbors("A").size() == 1 &&
            directed.getNeighbors("B").isEmpty(),
            "Directed graph"
        );

        // Test 2: Undirected graph
        Graph undirected = new Graph(false);
        undirected.addEdge("A", "B", 5);

        check(
            undirected.getNeighbors("A").size() == 1 &&
            undirected.getNeighbors("B").size() == 1,
            "Undirected graph"
        );

        // Test 3: Negative weights
        Graph negative = new Graph();
        negative.addEdge("A", "B", -3);

        check(
            negative.getEdges().get(0).weight == -3,
            "Negative weights"
        );

        // Test 4: Isolated vertex
        Graph isolated = new Graph();
        isolated.addVertex("A");

        check(
            isolated.getVertices().contains("A") &&
            isolated.getNeighbors("A").isEmpty(),
            "Isolated vertex"
        );

        // Test 5: Empty graph
        Graph empty = new Graph();

        check(
            empty.getVertices().isEmpty() &&
            empty.getEdges().isEmpty(),
            "Empty graph"
        );

        // Test 6: Duplicate vertex
        Graph duplicate = new Graph();
        duplicate.addVertex("A");
        duplicate.addVertex("A");

        check(
            duplicate.getVertices().size() == 1,
            "Duplicate vertex"
        );

        System.out.println("\nTotal: " + passed + "/6 tests passed.");
    }
}