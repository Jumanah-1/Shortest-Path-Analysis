import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Integration tests: both algorithms on the same Graph, compared against each other.
 * Plain Java, no JUnit.  Run: java -cp out IntegrationTests
 */
public class IntegrationTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testKnownGraph();
        testRandomGraphsAgree();
        testPathReconstruction();
        testUnreachableVertex();
        testSingleVertex();
        testNegativeEdgeNoCycle();
        testNegativeCycleDetected();
        testNegativeCycleUnreachableIsIgnored();
        testInvalidStart();
        testZeroWeightEdges();
        testUndirectedGraph();
        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    private static Graph sample() {
        Graph g = new Graph();
        g.addEdge("A", "B", 10);
        g.addEdge("A", "C", 3);
        g.addEdge("C", "B", 4);
        g.addEdge("B", "D", 2);
        g.addEdge("C", "D", 8);
        g.addEdge("C", "E", 2);
        g.addEdge("E", "D", 5);
        return g;
    }

    static void testKnownGraph() {
        Map<String, Double> dj = Dijkstra.dijkstra(sample(), "A").distances;
        Map<String, Double> bf = BellmanFord.bellmanFord(sample(), "A").distances();
        boolean ok = dj.get("A") == 0 && dj.get("B") == 7 && dj.get("C") == 3
                && dj.get("D") == 9 && dj.get("E") == 5;
        check("known graph: Dijkstra distances", ok);
        check("known graph: Bellman-Ford distances", dj.equals(bf));
    }

    static void testRandomGraphsAgree() {
        Random rnd = new Random(7);
        boolean allSame = true;
        for (int t = 0; t < 300; t++) {
            int v = 2 + rnd.nextInt(40);
            int e = v + rnd.nextInt(v * 3);
            Graph g = GraphGenerator.random(v, e, 20, t);
            String start = String.valueOf(rnd.nextInt(v));
            if (!Dijkstra.dijkstra(g, start).distances
                    .equals(BellmanFord.bellmanFord(g, start).distances())) {
                allSame = false;
                break;
            }
        }
        check("300 random graphs: both algorithms give identical distances", allSame);
    }

    static void testPathReconstruction() {
        List<String> expected = Arrays.asList("A", "C", "B", "D");
        Dijkstra.Result dj = Dijkstra.dijkstra(sample(), "A");
        BellmanFord.Result bf = BellmanFord.bellmanFord(sample(), "A");
        check("path reconstruction: Dijkstra A->D",
                expected.equals(Dijkstra.reconstructPath(dj.previous, "A", "D")));
        check("path reconstruction: Bellman-Ford A->D",
                expected.equals(Dijkstra.reconstructPath(bf.previous(), "A", "D")));
        check("path reconstruction: Bellman-Ford's own reconstructPath A->D",
                expected.equals(BellmanFord.reconstructPath(bf, "A", "D")));
        check("path to start is [start]",
                Arrays.asList("A").equals(Dijkstra.reconstructPath(dj.previous, "A", "A")));
    }

    static void testUnreachableVertex() {
        Graph g = new Graph();
        g.addEdge("A", "B", 2);
        g.addVertex("C");
        Dijkstra.Result dj = Dijkstra.dijkstra(g, "A");
        BellmanFord.Result bf = BellmanFord.bellmanFord(g, "A");
        check("unreachable: distance is Infinity (Dijkstra)", Double.isInfinite(dj.distances.get("C")));
        check("unreachable: distance is Infinity (Bellman-Ford)", Double.isInfinite(bf.distances().get("C")));
        check("unreachable: path is empty",
                Dijkstra.reconstructPath(dj.previous, "A", "C").isEmpty()
                        && Dijkstra.reconstructPath(bf.previous(), "A", "C").isEmpty());
    }

    static void testSingleVertex() {
        Graph g = new Graph();
        g.addVertex("A");
        check("single vertex: Dijkstra", Dijkstra.dijkstra(g, "A").distances.get("A") == 0);
        check("single vertex: Bellman-Ford", BellmanFord.bellmanFord(g, "A").distances().get("A") == 0);
    }

    static Graph negativeNoCycle() {
        Graph g = new Graph();
        g.addEdge("A", "B", 4);
        g.addEdge("A", "C", 5);
        g.addEdge("B", "D", 3);
        g.addEdge("C", "B", -3);
        return g;
    }

    static void testNegativeEdgeNoCycle() {
        check("negative edge: Dijkstra rejects the graph",
                throwsIllegalArgument(() -> Dijkstra.dijkstra(negativeNoCycle(), "A")));
        Map<String, Double> d = BellmanFord.bellmanFord(negativeNoCycle(), "A").distances();
        check("negative edge: Bellman-Ford handles it correctly",
                d.get("B") == 2 && d.get("C") == 5 && d.get("D") == 5);
    }

    static void testNegativeCycleDetected() {
        Graph g = new Graph();
        g.addEdge("A", "B", 1);
        g.addEdge("B", "C", -3);
        g.addEdge("C", "B", 1);
        g.addEdge("C", "D", 2);
        BellmanFord.Result r = BellmanFord.bellmanFord(g, "A");
        check("negative cycle: Bellman-Ford sets hasNegativeCycle = true", r.hasNegativeCycle());
        check("negative cycle: Bellman-Ford reconstructPath refuses (IllegalStateException)",
                throwsIllegalState(() -> BellmanFord.reconstructPath(r, "A", "D")));
        check("negative cycle: Dijkstra rejects (negative weights)",
                throwsIllegalArgument(() -> Dijkstra.dijkstra(g, "A")));
        check("no negative cycle: flag is false",
                !BellmanFord.bellmanFord(negativeNoCycle(), "A").hasNegativeCycle());
    }

    static void testNegativeCycleUnreachableIsIgnored() {
        Graph g = new Graph();
        g.addEdge("A", "B", 1);
        g.addEdge("C", "D", -5);
        g.addEdge("D", "C", 1); // negative cycle C<->D, not reachable from A
        BellmanFord.Result r = BellmanFord.bellmanFord(g, "A");
        check("negative cycle NOT reachable from start is ignored",
                !r.hasNegativeCycle() && r.distances().get("B") == 1);
    }

    static void testInvalidStart() {
        check("invalid start: Dijkstra throws",
                throwsIllegalArgument(() -> Dijkstra.dijkstra(sample(), "X")));
        check("invalid start: Bellman-Ford throws",
                throwsIllegalArgument(() -> BellmanFord.bellmanFord(sample(), "X")));
    }

    static void testZeroWeightEdges() {
        Graph g = new Graph();
        g.addEdge("A", "B", 0);
        g.addEdge("B", "C", 0);
        check("zero-weight edges: same result",
                Dijkstra.dijkstra(g, "A").distances.equals(BellmanFord.bellmanFord(g, "A").distances()));
    }

    static void testUndirectedGraph() {
        Graph g = new Graph(false);
        g.addEdge("A", "B", 3);
        g.addEdge("B", "C", 4);
        check("undirected graph: same result",
                Dijkstra.dijkstra(g, "C").distances.equals(BellmanFord.bellmanFord(g, "C").distances())
                        && Dijkstra.dijkstra(g, "C").distances.get("A") == 7);
    }

    private static boolean throwsIllegalState(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    private static boolean throwsIllegalArgument(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }
}
