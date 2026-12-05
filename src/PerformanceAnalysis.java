import java.util.*;
import java.io.*;
import java.nio.file.*;

public class PerformanceAnalysis {

    private static final int[] SIZES = {
            100, 250, 500, 1000, 2000
    };

    private static final int WARMUP_RUNS = 5;
    private static final int TEST_RUNS = 10;

    private static volatile BellmanFord.Result lastBellmanFord;
    private static volatile Dijkstra.Result lastDijkstra;

    // Generate a reproducible weighted graph.
    public static Graph generateGraph(
            int vertices, boolean dense, long seed) {

        Graph graph = new Graph(true);
        Random random = new Random(seed);

        for (int i = 0; i < vertices; i++) {
            graph.addVertex("V" + i);
        }

        // Ensure all vertices are reachable from V0.
        for (int i = 0; i < vertices - 1; i++) {
            graph.addEdge(
                    "V" + i,
                    "V" + (i + 1),
                    random.nextInt(100) + 1
            );
        }

        Set<Long> existingEdges = new HashSet<>();

        for (int i = 0; i < vertices - 1; i++) {
            existingEdges.add((long) i * vertices + i + 1);
        }

        int targetEdges = dense
                ? vertices * (vertices - 1) / 4
                : vertices * 3;

        targetEdges = Math.min(
                targetEdges, vertices * (vertices - 1)
        );

        while (existingEdges.size() < targetEdges) {

            int source = random.nextInt(vertices);
            int destination = random.nextInt(vertices);

            if (source == destination) {
                continue;
            }

            long edgeKey =
                    (long) source * vertices + destination;

            if (existingEdges.add(edgeKey)) {
                graph.addEdge(
                        "V" + source,
                        "V" + destination,
                        random.nextInt(100) + 1
                );
            }
        }

        return graph;
    }

    // Verify that both algorithms produce equal distances.
    public static boolean verifyResults(Graph graph) {

        BellmanFord.Result bf =
                BellmanFord.bellmanFord(graph, "V0");

        Dijkstra.Result dj =
                Dijkstra.dijkstra(graph, "V0");

        if (bf.hasNegativeCycle()) {
            return false;
        }

        for (String vertex : graph.getVertices()) {

            double bfDistance = bf.distances().get(vertex);
            double djDistance = dj.distances.get(vertex);

            if (Double.compare(bfDistance, djDistance) == 0) {
                continue;
            }

            if (!Double.isFinite(bfDistance)
                    || !Double.isFinite(djDistance)
                    || Math.abs(bfDistance - djDistance) > 1e-9) {
                return false;
            }
        }

        return true;
    }

    private static long timeBellmanFord(Graph graph) {

        long start = System.nanoTime();

        BellmanFord.Result result =
                BellmanFord.bellmanFord(graph, "V0");

        long end = System.nanoTime();

        lastBellmanFord = result;

        return end - start;
    }

    private static long timeDijkstra(Graph graph) {

        long start = System.nanoTime();

        Dijkstra.Result result =
                Dijkstra.dijkstra(graph, "V0");

        long end = System.nanoTime();

        lastDijkstra = result;

        return end - start;
    }

    // Measure both algorithms using alternating execution order.
    public static double[] measurePerformance(Graph graph) {

        for (int i = 0; i < WARMUP_RUNS; i++) {

            if (i % 2 == 0) {
                timeBellmanFord(graph);
                timeDijkstra(graph);
            } else {
                timeDijkstra(graph);
                timeBellmanFord(graph);
            }
        }

        long totalBF = 0;
        long totalDJ = 0;

        for (int i = 0; i < TEST_RUNS; i++) {

            if (i % 2 == 0) {
                totalBF += timeBellmanFord(graph);
                totalDJ += timeDijkstra(graph);
            } else {
                totalDJ += timeDijkstra(graph);
                totalBF += timeBellmanFord(graph);
            }
        }

        return new double[]{
                totalBF / (double) TEST_RUNS / 1_000_000.0,
                totalDJ / (double) TEST_RUNS / 1_000_000.0
        };
    }

    public static void main(String[] args) throws IOException {

        Files.createDirectories(Path.of("results"));

        String fileName =
                "results/algorithm_comparison.csv";

        try (PrintWriter writer = new PrintWriter(fileName)) {

            writer.println(
                    "GraphType,Vertices,Edges,"
                    + "BellmanFordMs,DijkstraMs,"
                    + "DijkstraSpeedup,ResultsMatch"
            );

            System.out.println(
                    "SHORTEST PATH PERFORMANCE COMPARISON"
            );

            System.out.println("Warm-up runs: " + WARMUP_RUNS);
            System.out.println("Measured runs: " + TEST_RUNS);
            System.out.println("Random seed: 42");
            System.out.println("Edge weights: 1-100");
            System.out.println("--------------------------------");

            System.out.printf(
                    "%-8s %-8s %-10s %-12s %-12s %-10s %-8s%n",
                    "Type", "Vertices", "Edges",
                    "BF (ms)", "DJ (ms)", "Speedup", "Match"
            );

            for (boolean dense : new boolean[]{false, true}) {

                String graphType = dense ? "Dense" : "Sparse";

                for (int size : SIZES) {

                    Graph graph = generateGraph(size, dense, 42L);

                    int edges = graph.getEdges().size();

                    boolean match = verifyResults(graph);

                    if (!match) {
                        throw new IllegalStateException(
                                "Algorithm results do not match."
                        );
                    }

                    double[] times = measurePerformance(graph);

                    double bfTime = times[0];
                    double djTime = times[1];

                    double speedup = bfTime / djTime;

                    System.out.printf(
                            Locale.US,
                            "%-8s %-8d %-10d %-12.4f "
                            + "%-12.4f %-10.2f %-8s%n",
                            graphType, size, edges,
                            bfTime, djTime, speedup, "YES"
                    );

                    writer.printf(
                            Locale.US,
                            "%s,%d,%d,%.6f,%.6f,%.4f,%b%n",
                            graphType, size, edges,
                            bfTime, djTime, speedup, match
                    );
                }
            }
        }

        System.out.println("--------------------------------");
        System.out.println("Results saved to: " + fileName);
    }
}