# Bellman-Ford Algorithm

## 1. Overview

Bellman-Ford is a single-source shortest path algorithm
that calculates the minimum distance from a starting
vertex to all other vertices in a weighted graph.

Unlike Dijkstra's algorithm, Bellman-Ford supports
negative edge weights and can detect reachable
negative-weight cycles.

## 2. Algorithm Steps

1. Initialize all vertex distances to infinity.
2. Set the starting vertex distance to zero.
3. Relax all edges up to V - 1 times.
4. Stop early if no distance is updated.
5. Perform an additional edge scan to detect
   reachable negative-weight cycles.
6. Return distances, predecessors, and cycle status.

## 3. Pseudocode

    BellmanFord(Graph, source):

        for each vertex v in Graph:
            distance[v] = infinity
            previous[v] = null

        distance[source] = 0

        repeat V - 1 times:
            updated = false

            for each edge (u, v, w):
                if distance[u] != infinity:
                    if distance[u] + w < distance[v]:
                        distance[v] = distance[u] + w
                        previous[v] = u
                        updated = true

            if updated == false:
                break

        for each edge (u, v, w):
            if distance[u] != infinity:
                if distance[u] + w < distance[v]:
                    return negative cycle detected

        return distance, previous

## 4. Time Complexity

- Initialization: O(V)
- Edge relaxation: O(VE)
- Negative cycle detection: O(E)
- Worst-case time complexity: O(VE)
- Best-case time complexity with early stopping: O(V + E)

For sparse graphs where E = O(V), the worst-case
time complexity becomes O(V^2).

For dense graphs where E = O(V^2), the worst-case
time complexity becomes O(V^3).

## 5. Space Complexity

The standard Bellman-Ford algorithm requires O(V)
auxiliary space for distances and predecessors.

In the current Java implementation, getEdges()
creates an additional list containing all edges.

Therefore:

- Standard auxiliary space: O(V)
- Current implementation auxiliary space: O(V + E)
- Graph storage: O(V + E)

## 6. Special Cases

The implementation supports:

- Positive edge weights.
- Negative edge weights.
- Zero-weight edges.
- Reachable negative cycle detection.
- Unreachable vertices.
- Invalid starting vertex detection.
- Directed and undirected graphs.
- Single-vertex graphs.
- Shortest path reconstruction.

Path reconstruction is disabled when a reachable
negative cycle is detected.
The result stores the original source vertex to
prevent incorrect shortest path reconstruction.
## 7. Testing Results

Total tests: 17
Passed: 17
Failed: 0
Success rate: 100%

All implemented test cases passed successfully.

Additional edge-case tests:

- Multiple alternative paths.
- Parallel edges.
- Large edge weights.
- Negative self-loop.
- Incorrect source rejection.

## 8. Experimental Methodology

Programming language: Java

Graph types:
- Sparse graphs
- Dense graphs

Input sizes:
- 100 vertices
- 250 vertices
- 500 vertices
- 1000 vertices
- 2000 vertices

Each graph was generated using a fixed random seed
of 42 to improve reproducibility.

All benchmark edge weights were positive to allow
a fair future comparison with Dijkstra's algorithm.

Each experiment included:

- 5 JVM warm-up runs.
- 10 measured execution runs.
- Average execution time in milliseconds.
- Timing using System.nanoTime().

Graph generation was excluded from execution timing.

## 9. Experimental Results

| Graph Type | Vertices | Edges | Average Time (ms) |
|------------|----------|-------|-------------------|
| Sparse | 100 | 300 | 1.0836 |
| Sparse | 250 | 750 | 1.1850 |
| Sparse | 500 | 1500 | 1.5636 |
| Sparse | 1000 | 3000 | 3.6557 |
| Sparse | 2000 | 6000 | 5.6774 |
| Dense | 100 | 2475 | 0.8495 |
| Dense | 250 | 15562 | 7.0046 |
| Dense | 500 | 62375 | 20.8537 |
| Dense | 1000 | 249750 | 88.0282 |
| Dense | 2000 | 999500 | 348.1298 |

## 10. Performance Discussion

The experimental results show that graph density
has a significant impact on execution time.

For 2000 vertices, the dense graph required
approximately 61.3 times more execution time
than the sparse graph.

Small fluctuations in execution time may result
from JVM optimization, system activity, early
termination, and differences in relaxation behavior.

The experimental results are consistent with
the expected impact of increasing edge counts.

However, these measurements do not independently
prove the theoretical worst-case complexity.

## 11. Advantages

- Supports negative edge weights.
- Detects reachable negative-weight cycles.
- Provides shortest path distances.
- Supports path reconstruction.
- Relatively straightforward implementation.

## 12. Disadvantages

- High worst-case time complexity.
- Less suitable for large dense graphs.
- Repeated edge relaxation can be expensive.
- Shortest paths may be undefined for vertices
  affected by reachable negative cycles.

## 13. Conclusion

Bellman-Ford successfully calculates shortest paths
in weighted graphs and detects reachable negative
cycles.

All 17 implemented correctness tests passed.

The performance experiments demonstrate the
impact of graph size and density on execution time.

A final experimental comparison with Dijkstra
will be conducted using identical graph inputs
and the same Java environment.

## 14. Team Contribution

Contributor: Bayader Alotaibi

Responsibilities:

- Bellman-Ford implementation.
- Negative weight handling.
- Negative cycle detection.
- Unit testing.
- Performance benchmarking.
- Experimental data collection.
- Time and space complexity analysis.
- Algorithm documentation.