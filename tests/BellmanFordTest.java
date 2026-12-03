import java.util.*;

public class BellmanFordTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    public static void main(String[] args) {

        // Test 1: Positive weights
        Graph g1 = new Graph();
        g1.addEdge("A", "B", 4);
        g1.addEdge("A", "C", 5);
        g1.addEdge("B", "C", 2);

        var r1 = BellmanFord.bellmanFord(g1, "A");

        check("Positive weights",
                r1.distances().get("C") == 5L);

        // Test 2: Negative weights
        Graph g2 = new Graph();
        g2.addEdge("A", "B", 4);
        g2.addEdge("A", "C", 5);
        g2.addEdge("B", "C", -2);

        var r2 = BellmanFord.bellmanFord(g2, "A");

        check("Negative weights",
                r2.distances().get("C") == 2L);

        // Test 3: Path reconstruction
        check("Shortest path reconstruction",
                BellmanFord.reconstructPath(r2, "A", "C")
                        .equals(List.of("A", "B", "C")));

        // Test 4: Negative cycle
        Graph g3 = new Graph();
        g3.addEdge("A", "B", 1);
        g3.addEdge("B", "C", -3);
        g3.addEdge("C", "A", 1);

        var r3 = BellmanFord.bellmanFord(g3, "A");

        check("Negative cycle detection",
                r3.hasNegativeCycle());

        // Test 5: Unreachable vertex
        Graph g4 = new Graph();
        g4.addEdge("A", "B", 2);
        g4.addVertex("C");

        var r4 = BellmanFord.bellmanFord(g4, "A");

        check("Unreachable vertex",
                r4.distances().get("C") == BellmanFord.INF);

        // Test 6: Unreachable path
        check("Unreachable path",
                BellmanFord.reconstructPath(r4, "A", "C")
                        .isEmpty());

        // Test 7: Start equals destination
        check("Start equals destination",
                BellmanFord.reconstructPath(r4, "A", "A")
                        .equals(List.of("A")));

        // Test 8: Invalid starting vertex
        boolean invalidStart = false;

        try {
            BellmanFord.bellmanFord(g4, "X");
        } catch (IllegalArgumentException e) {
            invalidStart = true;
        }

        check("Invalid starting vertex", invalidStart);

        // Test 9: Zero-weight edge
        Graph g5 = new Graph();
        g5.addEdge("A", "B", 0);

        var r5 = BellmanFord.bellmanFord(g5, "A");

        check("Zero-weight edge",
                r5.distances().get("B") == 0L);

        // Test 10: Undirected graph
        Graph g6 = new Graph(false);
        g6.addEdge("A", "B", 3);

        var r6 = BellmanFord.bellmanFord(g6, "B");

        check("Undirected graph",
                r6.distances().get("A") == 3L);

        // Test 11: Unreachable negative cycle
        Graph g7 = new Graph();
        g7.addEdge("A", "B", 2);
        g7.addEdge("C", "D", -3);
        g7.addEdge("D", "C", 1);

        var r7 = BellmanFord.bellmanFord(g7, "A");

        check("Unreachable negative cycle",
                !r7.hasNegativeCycle());

        // Test 12: Single vertex
        Graph g8 = new Graph();
        g8.addVertex("A");

        var r8 = BellmanFord.bellmanFord(g8, "A");

        check("Single vertex graph",
                r8.distances().get("A") == 0L
                        && !r8.hasNegativeCycle());
        // Test 13: Multiple alternative paths
        Graph g9 = new Graph();
        g9.addEdge("A", "B", 10);
        g9.addEdge("A", "C", 2);
        g9.addEdge("C", "B", 3);
        g9.addEdge("B", "D", 1);
        g9.addEdge("C", "D", 20);

        var r9 = BellmanFord.bellmanFord(g9, "A");

        check("Multiple alternative paths",
                r9.distances().get("D") == 6L
                        && BellmanFord.reconstructPath(r9, "A", "D")
                        .equals(List.of("A", "C", "B", "D")));

        // Test 14: Parallel edges
        Graph g10 = new Graph();
        g10.addEdge("A", "B", 10);
        g10.addEdge("A", "B", 3);
        g10.addEdge("A", "B", 7);

        var r10 = BellmanFord.bellmanFord(g10, "A");

        check("Parallel edges",
                r10.distances().get("B") == 3L);

        // Test 15: Large edge weights
        Graph g11 = new Graph();
        g11.addEdge("A", "B", Integer.MAX_VALUE);
        g11.addEdge("B", "C", Integer.MAX_VALUE);

        var r11 = BellmanFord.bellmanFord(g11, "A");

        check("Large edge weights",
                r11.distances().get("C") == 4294967294L);

        // Test 16: Negative self-loop
        Graph g12 = new Graph();
        g12.addEdge("A", "A", -1);

        var r12 = BellmanFord.bellmanFord(g12, "A");

        check("Negative self-loop",
                r12.hasNegativeCycle());

        // Test 17: Incorrect source with zero distance
        Graph g13 = new Graph();
        g13.addEdge("A", "B", 0);
        g13.addEdge("B", "C", 5);

        var r13 = BellmanFord.bellmanFord(g13, "A");

        check("Incorrect source rejection",
                r13.distances().get("B") == 0L
                        && BellmanFord.reconstructPath(r13, "B", "C")
                        .isEmpty()
                        && BellmanFord.reconstructPath(r13, "A", "C")
                        .equals(List.of("A", "B", "C")));
        // Test 18: Positive decimal weights
        Graph g14 = new Graph();
        g14.addEdge("A", "B", 1.2);
        g14.addEdge("B", "C", 2.4);
        g14.addEdge("A", "C", 5.5);

        var r14 = BellmanFord.bellmanFord(g14, "A");

        check("Positive decimal weights",
                Math.abs(r14.distances().get("C") - 3.6) < 1e-9
                        && BellmanFord.reconstructPath(r14, "A", "C")
                        .equals(List.of("A", "B", "C")));

        // Test 19: Negative decimal weights
        Graph g15 = new Graph();
        g15.addEdge("A", "B", 2.5);
        g15.addEdge("B", "C", -1.3);
        g15.addEdge("A", "C", 4.0);

        var r15 = BellmanFord.bellmanFord(g15, "A");

        check("Negative decimal weights",
                Math.abs(r15.distances().get("C") - 1.2) < 1e-9
                        && !r15.hasNegativeCycle()
                        && BellmanFord.reconstructPath(r15, "A", "C")
                        .equals(List.of("A", "B", "C")));
        System.out.println("----------------------------");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            System.exit(1);
        }
    }
}