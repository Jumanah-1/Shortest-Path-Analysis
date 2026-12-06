import java.util.List;
import java.util.Map;

/**
 * Demonstrates both algorithms (for the presentation) and runs the experiments.
 *   java Main        -> demo + benchmark
 *   java Main demo   -> demo only
 *   java Main bench  -> benchmark only
 */
public class Main {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0].toLowerCase() : "all";
        if (mode.equals("all") || mode.equals("demo")) {
            demo();
        }
        if (mode.equals("all") || mode.equals("bench")) {
            try {
                PerformanceAnalysis.main(new String[0]);
                WorstCaseAnalysis.main(new String[0]);
            } catch (java.io.IOException e) {
                System.out.println("Benchmark failed: " + e.getMessage());
            }
        }
    }

    private static void demo() {
        System.out.println("=== Demo 1: normal graph (both algorithms) ===");
        Graph g = new Graph();
        g.addEdge("A", "B", 10);
        g.addEdge("A", "C", 3);
        g.addEdge("C", "B", 4);
        g.addEdge("B", "D", 2);
        g.addEdge("C", "D", 8);
        g.addEdge("C", "E", 2);
        g.addEdge("E", "D", 5);
        Dijkstra.Result dj = Dijkstra.dijkstra(g, "A");
        BellmanFord.Result bf = BellmanFord.bellmanFord(g, "A");
        printResult("Dijkstra", "A", g, dj.distances, dj.previous);
        printResult("Bellman-Ford", "A", g, bf.distances(), bf.previous());

        System.out.println("\n=== Demo 2: negative edge, no negative cycle ===");
        Graph neg = new Graph();
        neg.addEdge("A", "B", 4);
        neg.addEdge("A", "C", 5);
        neg.addEdge("B", "D", 3);
        neg.addEdge("C", "B", -3);
        try {
            Dijkstra.dijkstra(neg, "A");
        } catch (IllegalArgumentException e) {
            System.out.println("Dijkstra rejected the graph: " + e.getMessage());
        }
        BellmanFord.Result nr = BellmanFord.bellmanFord(neg, "A");
        printResult("Bellman-Ford", "A", neg, nr.distances(), nr.previous());

        System.out.println("\n=== Demo 3: negative cycle ===");
        Graph cyc = new Graph();
        cyc.addEdge("A", "B", 1);
        cyc.addEdge("B", "C", -3);
        cyc.addEdge("C", "B", 1);
        cyc.addEdge("C", "D", 2);
        BellmanFord.Result cr = BellmanFord.bellmanFord(cyc, "A");
        System.out.println("Bellman-Ford: hasNegativeCycle = " + cr.hasNegativeCycle());
        try {
            BellmanFord.reconstructPath(cr, "A", "D");
        } catch (IllegalStateException e) {
            System.out.println("reconstructPath refused: " + e.getMessage());
        }

        System.out.println("\n=== Demo 4: unreachable vertex ===");
        Graph un = new Graph();
        un.addEdge("A", "B", 2);
        un.addVertex("C");
        Dijkstra.Result ur = Dijkstra.dijkstra(un, "A");
        System.out.println("Path A -> C: " + Dijkstra.reconstructPath(ur.previous, "A", "C")
                + " (empty = unreachable)");
        System.out.println();
    }

    private static void printResult(String name, String start, Graph g,
                                    Map<String, Double> dist, Map<String, String> prev) {
        System.out.println(name + " from vertex " + start + ":");
        for (String v : g.getVertices()) {
            List<String> path = Dijkstra.reconstructPath(prev, start, v);
            double d = dist.get(v);
            String ds = Double.isInfinite(d) ? "unreachable" : String.valueOf(d);
            System.out.println("  to " + v + ": distance = " + ds + ", path = " + path);
        }
    }
}
