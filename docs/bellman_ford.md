# Bellman-Ford Algorithm

## 1. Overview

Bellman-Ford is a single-source shortest path algorithm
that calculates the minimum distance from a starting
vertex to all other vertices in a weighted graph.

Unlike Dijkstra's algorithm, Bellman-Ford supports
negative edge weights and can detect reachable
negative-weight cycles.

Both algorithms are implemented in Java and use
a shared Graph data structure.

## 2. Algorithm Steps

1. Initialize all vertex distances to infinity.
2. Set the starting vertex distance to zero.
3. Relax all edges up to V - 1 times.
4. Stop early if no distance is updated.
5. Perform an additional edge scan to detect
   reachable negative-weight cycles.
6. Return distances, predecessors, cycle status,
   and the original source vertex.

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

        return distance, previous, cycle status, source

## 4. Time Complexity

Let V represent the number of vertices and E
represent the number of edges.

- Initialization: O(V)
- Edge relaxation: O(VE)
- Negative cycle detection: O(E)
- General worst-case complexity: O(V + VE)
- Conventional worst-case complexity: O(VE)
  for graphs with at least one edge.
- Best-case complexity with early stopping: O(V + E)

For sparse graphs where E = O(V), the worst-case
time complexity is O(V^2).

For dense graphs where E = O(V^2), the worst-case
time complexity is O(V^3).

## 5. Space Complexity

The standard Bellman-Ford algorithm requires O(V)
auxiliary space for distances and predecessors.

In the current Java implementation, getEdges()
creates an additional list containing all edges.

Therefore:

- Standard auxiliary space: O(V)
- Current implementation auxiliary space: O(V + E)
- Graph storage: O(V + E)

## 6. Implementation and Special Cases

The shared Graph structure uses double values
for edge weights.

Bellman-Ford also uses double values for distances
and Double.POSITIVE_INFINITY for unreachable vertices.

The implementation supports:

- Positive edge weights.
- Negative edge weights.
- Positive and negative decimal weights.
- Zero-weight edges.
- Reachable negative cycle detection.
- Unreachable vertices.
- Invalid starting vertex detection.
- Directed and undirected graphs.
- Single-vertex graphs.
- Parallel edges.
- Large edge weights.
- Shortest path reconstruction.

Path reconstruction is disabled when a reachable
negative cycle is detected.

The result stores the original source vertex to
prevent incorrect shortest path reconstruction.

Floating-point arithmetic may introduce small
rounding differences when processing decimal weights.

## 7. Testing Results

| Test Suite | Passed | Failed |
|------------|--------|--------|
| Bellman-Ford | 19 | 0 |
| Dijkstra | 11 | 0 |
| Shared Graph | 6 | 0 |
| Total | 36 | 0 |

Overall success rate: 100%.

Bellman-Ford test cases:

1. Positive weights.
2. Negative weights.
3. Shortest path reconstruction.
4. Negative cycle detection.
5. Unreachable vertex.
6. Unreachable path.
7. Start equals destination.
8. Invalid starting vertex.
9. Zero-weight edge.
10. Undirected graph.
11. Unreachable negative cycle.
12. Single vertex graph.
13. Multiple alternative paths.
14. Parallel edges.
15. Large edge weights.
16. Negative self-loop.
17. Incorrect source rejection.
18. Positive decimal weights.
19. Negative decimal weights.

## 8. Experimental Methodology

Both algorithms were evaluated using Java on
the same computer and identical graph inputs.

Graph types:

- Sparse directed graphs.
- Dense directed graphs.

Input sizes:

- 100 vertices.
- 250 vertices.
- 500 vertices.
- 1000 vertices.
- 2000 vertices.

Experimental settings:

- Random seed: 42.
- Edge weights: positive integers from 1 to 100.
- Starting vertex: V0.
- Sparse graph edges: 3V.
- Dense graph edges: floor(V(V - 1) / 4).
- Warm-up runs: 5 per algorithm.
- Measured runs: 10 per algorithm.
- Timing method: System.nanoTime().
- Measurement unit: milliseconds.

The execution order was alternated between
the algorithms to reduce ordering bias.

Graph generation and result verification were
excluded from the measured execution time.

Both algorithms were verified to produce
matching shortest path distances before timing.

Positive weights were selected because Dijkstra
does not support negative edge weights.

## 9. Experimental Results

| Graph Type | Vertices | Edges | Bellman-Ford (ms) | Dijkstra (ms) | Speedup |
|------------|----------|-------|-------------------|---------------|---------|
| Sparse | 100 | 300 | 0.6973 | 0.3689 | 1.89x |
| Sparse | 250 | 750 | 1.0300 | 0.7088 | 1.45x |
| Sparse | 500 | 1500 | 1.1122 | 0.5270 | 2.11x |
| Sparse | 1000 | 3000 | 3.2572 | 1.4066 | 2.32x |
| Sparse | 2000 | 6000 | 3.7426 | 2.5649 | 1.46x |
| Dense | 100 | 2475 | 0.6129 | 0.3455 | 1.77x |
| Dense | 250 | 15562 | 4.9257 | 0.9350 | 5.27x |
| Dense | 500 | 62375 | 29.1576 | 5.4589 | 5.34x |
| Dense | 1000 | 249750 | 98.7959 | 22.8215 | 4.33x |
| Dense | 2000 | 999500 | 602.5758 | 128.0159 | 4.71x |

Speedup = Bellman-Ford execution time /
Dijkstra execution time.

All ten experimental cases produced matching
shortest path distances.

Full experimental data:

[Algorithm Comparison CSV](../results/algorithm_comparison.csv)

## 10. Performance Charts

### Sparse Graphs

![Sparse Graph Comparison](../results/sparse_comparison.png)

### Dense Graphs

![Dense Graph Comparison](../results/dense_comparison.png)

## 11. Performance Discussion

Dijkstra achieved lower execution times in all
ten experimental cases.

For sparse graphs, Dijkstra was approximately
1.45 to 2.32 times faster.

For dense graphs, Dijkstra was approximately
1.77 to 5.34 times faster.

For the largest dense graph, containing 2000
vertices and 999500 edges:

- Bellman-Ford: 602.5758 ms.
- Dijkstra: 128.0159 ms.
- Dijkstra speedup: 4.71x.
- Execution time reduction: approximately 78.8%.

For Bellman-Ford, the dense graph with 2000
vertices required approximately 161 times
more execution time than the corresponding
sparse graph.

These results demonstrate the significant
impact of graph density on execution time.

Dijkstra uses a priority queue to select
vertices with the smallest tentative distance.

Bellman-Ford repeatedly relaxes edges, which
can require substantially more processing.

Small timing fluctuations may result from JVM
optimization, garbage collection, system
activity, and early termination.

The experiments use one generated graph per
size and density with repeated execution runs.

Therefore, these measurements describe the
tested inputs and do not independently prove
the theoretical worst-case complexity.

## 12. Algorithm Comparison

| Feature | Bellman-Ford | Dijkstra |
|---------|--------------|----------|
| Problem | Single-source shortest path | Single-source shortest path |
| Main technique | Repeated edge relaxation | Greedy priority queue |
| Negative weights | Supported | Not supported |
| Negative cycle detection | Supported | Not supported |
| Decimal weights | Supported | Supported |
| Worst-case time | O(V + VE) | O(V + E log(E + 1)) |
| Typical application | Graphs with negative weights | Graphs with non-negative weights |

For simple graphs, the Dijkstra implementation's
time complexity is commonly expressed as
O((V + E) log V).

The current Dijkstra implementation may store
multiple entries for the same vertex in its
priority queue.

Both implementations require O(V + E)
auxiliary space in the worst case because of
their current data structures and edge copying.

## 13. Advantages and Disadvantages

### Advantages of Bellman-Ford

- Supports negative edge weights.
- Detects reachable negative-weight cycles.
- Calculates shortest path distances.
- Supports path reconstruction.
- Relatively straightforward implementation.

### Disadvantages of Bellman-Ford

- High worst-case time complexity.
- Less suitable for large dense graphs.
- Repeated edge relaxation can be expensive.
- Shortest paths may be undefined for vertices
  affected by reachable negative cycles.

## 14. Conclusion

Bellman-Ford successfully calculates shortest
paths in weighted graphs and detects reachable
negative-weight cycles.

All 19 Bellman-Ford correctness tests passed.

The shared Graph structure was successfully
integrated with both Java algorithms.

All 36 tests across the three test suites passed.

The experimental comparison produced matching
shortest path distances in all ten cases.

Dijkstra demonstrated better execution-time
performance for the tested non-negative graphs.

However, Bellman-Ford remains necessary when
negative edge weights must be supported or
reachable negative cycles must be detected.

The appropriate algorithm depends on graph
conditions and application requirements.

## 15. Team Contribution

Contributor: Bayader Alotaibi

Responsibilities:

- Bellman-Ford implementation in Java.
- Negative and decimal weight handling.
- Negative cycle detection.
- Shortest path reconstruction.
- Correctness and edge-case testing.
- Shared Graph integration with Dijkstra.
- Comparative performance benchmarking.
- Experimental data collection and verification.
- CSV results generation.
- Performance chart generation.
- Time and space complexity analysis.
- Experimental comparison and discussion.
- Bellman-Ford documentation.
