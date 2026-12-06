import java.util.Random;

/** Builds graphs for the experiments (vertices are named "0", "1", ... "n-1"). Weights are non-negative. */
public class GraphGenerator {

    /** Random graph; a chain 0->1->...->n-1 makes every vertex reachable from "0". */
    public static Graph random(int vertices, int edges, int maxWeight, long seed) {
        Random rnd = new Random(seed);
        Graph g = new Graph();
        for (int i = 0; i < vertices; i++) {
            g.addVertex(String.valueOf(i));
        }
        for (int i = 0; i + 1 < vertices; i++) {
            g.addEdge(String.valueOf(i), String.valueOf(i + 1), 1 + rnd.nextInt(maxWeight));
        }
        int remaining = Math.max(0, edges - (vertices - 1));
        for (int i = 0; i < remaining; i++) {
            int u = rnd.nextInt(vertices);
            int v = rnd.nextInt(vertices);
            if (u != v) {
                g.addEdge(String.valueOf(u), String.valueOf(v), 1 + rnd.nextInt(maxWeight));
            }
        }
        return g;
    }

}
