import java.util.*;
import java.io.*;
import java.nio.file.*;

public class PerformanceAnalysis {

    private static final int[] SIZES = {
            100, 250, 500, 1000, 2000
    };

    private static final int WARMUP_RUNS = 5;
    private static final int TEST_RUNS = 10;

    private static volatile BellmanFord.Result lastResult;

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

        // Generate additional unique edges.
        Set<Long> existingEdges = new HashSet<>();

        for (int i = 0; i < vertices - 1; i++) {
            existingEdges.add((long) i * vertices + i + 1);
        }

        int targetEdges = dense
                ? vertices * (vertices - 1) / 4
                : vertices * 3;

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

    // Measure average execution time in milliseconds.
    public static double measureBellmanFord(Graph graph) {

        // JVM warm-up.
        for (int i = 0; i < WARMUP_RUNS; i++) {
            lastResult = BellmanFord.bellmanFord(graph, "V0");
        }

        long totalTime = 0;

        for (int i = 0; i < TEST_RUNS; i++) {

            long startTime = System.nanoTime();

            BellmanFord.Result result =
                    BellmanFord.bellmanFord(graph, "V0");

            long endTime = System.nanoTime();

            lastResult = result;
            totalTime += endTime - startTime;
        }

        return totalTime / (double) TEST_RUNS / 1_000_000.0;
    }

    public static void main(String[] args) throws IOException {

        Files.createDirectories(Path.of("results"));

        String fileName = "results/bellman_ford_performance.csv";

        try (PrintWriter writer = new PrintWriter(fileName)) {

            writer.println(
                    "GraphType,Vertices,Edges,AverageTimeMs"
            );

            System.out.println("BELLMAN-FORD PERFORMANCE ANALYSIS");
            System.out.println("Warm-up runs: " + WARMUP_RUNS);
            System.out.println("Measured runs: " + TEST_RUNS);
            System.out.println("--------------------------------");

            System.out.printf(
                    "%-12s %-10s %-12s %-15s%n",
                    "Graph Type", "Vertices", "Edges", "Time (ms)"
            );

            for (boolean dense : new boolean[]{false, true}) {

                String graphType = dense ? "Dense" : "Sparse";

                for (int size : SIZES) {

                    Graph graph = generateGraph(size, dense, 42L);

                    int edges = graph.getEdges().size();

                    double averageTime = measureBellmanFord(graph);

                    System.out.printf(
                            Locale.US,
                            "%-12s %-10d %-12d %-15.4f%n",
                            graphType,
                            size,
                            edges,
                            averageTime
                    );

                    writer.printf(
                            Locale.US,
                            "%s,%d,%d,%.6f%n",
                            graphType,
                            size,
                            edges,
                            averageTime
                    );
                }
            }
        }

        System.out.println("--------------------------------");
        System.out.println("Results saved to: " + fileName);
    }
}