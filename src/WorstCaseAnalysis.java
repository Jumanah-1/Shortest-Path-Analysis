import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Worst-case experiment for Bellman-Ford (added by Bushra on top of Bayader's PerformanceAnalysis).
 *
 * It reuses PerformanceAnalysis.measurePerformance and verifyResults, so the measurement method is
 * exactly the same (warm-up runs, alternating order, averaged runs, start vertex "V0").
 *
 * Graph design: a chain V0 -> V1 -> ... -> V(n-1) with weight 1, but the vertices are inserted in
 * REVERSE order. Bellman-Ford scans edges in insertion order, so every pass over the edge list
 * fixes only one more vertex and about V passes are needed (the O(V*E) worst case).
 * Extra heavy edges (weight 10*V, never part of a shortest path) bring the total to 5V edges.
 */
public class WorstCaseAnalysis {

    private static final int[] SIZES = {250, 500, 1000, 2000, 4000};

    public static Graph generateWorstCaseGraph(int vertices, long seed) {

        Graph graph = new Graph(true);
        Random random = new Random(seed);

        for (int i = vertices - 1; i >= 0; i--) {
            graph.addVertex("V" + i);
        }

        Set<Long> existingEdges = new HashSet<>();

        for (int i = 0; i < vertices - 1; i++) {
            graph.addEdge("V" + i, "V" + (i + 1), 1);
            existingEdges.add((long) i * vertices + i + 1);
        }

        int targetEdges = Math.min(vertices * 5, vertices * (vertices - 1));
        double heavyWeight = 10.0 * vertices;

        while (existingEdges.size() < targetEdges) {

            int source = random.nextInt(vertices);
            int destination = random.nextInt(vertices);

            if (source == destination) {
                continue;
            }

            long edgeKey = (long) source * vertices + destination;

            if (existingEdges.add(edgeKey)) {
                graph.addEdge("V" + source, "V" + destination, heavyWeight);
            }
        }

        return graph;
    }

    public static void main(String[] args) throws IOException {

        Files.createDirectories(Path.of("results"));

        String fileName = "results/worst_case_comparison.csv";

        System.out.println();
        System.out.println("BELLMAN-FORD WORST CASE (reversed chain, E = 5V)");
        System.out.println("--------------------------------");
        System.out.printf("%-8s %-10s %-12s %-12s %-10s %-8s%n",
                "Vertices", "Edges", "BF (ms)", "DJ (ms)", "Speedup", "Match");

        try (PrintWriter writer = new PrintWriter(fileName)) {

            writer.println("GraphType,Vertices,Edges,BellmanFordMs,DijkstraMs,DijkstraSpeedup,ResultsMatch");

            for (int size : SIZES) {

                Graph graph = generateWorstCaseGraph(size, 42L);
                int edges = graph.getEdges().size();

                boolean match = PerformanceAnalysis.verifyResults(graph);

                if (!match) {
                    throw new IllegalStateException("Algorithm results do not match.");
                }

                double[] times = PerformanceAnalysis.measurePerformance(graph);
                double bfTime = times[0];
                double djTime = times[1];
                double speedup = bfTime / djTime;

                System.out.printf(Locale.US, "%-8d %-10d %-12.4f %-12.4f %-10.2f %-8s%n",
                        size, edges, bfTime, djTime, speedup, "YES");

                writer.printf(Locale.US, "WorstCase,%d,%d,%.6f,%.6f,%.4f,%b%n",
                        size, edges, bfTime, djTime, speedup, match);
            }
        }

        System.out.println("--------------------------------");
        System.out.println("Results saved to: " + fileName);
    }
}
