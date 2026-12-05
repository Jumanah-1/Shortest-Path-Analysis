# Dijkstra's Shortest Path Algorithm

## 1. Problem Description

The Shortest Path Problem aims to find the minimum-cost path
between vertices in a weighted graph.

It has practical applications in navigation systems, computer
networks, transportation, and route optimization.

## 2. Algorithm Overview

Dijkstra's algorithm is a greedy algorithm that computes the
shortest distances from a starting vertex to all reachable
vertices in a weighted graph with non-negative edge weights.

The implementation uses Java and a min-heap PriorityQueue
to efficiently select the vertex with the smallest distance.

## 3. Graph Representation

The graph is represented using an adjacency list.

Supported features:

- Directed and undirected graphs.
- Weighted edges.
- Isolated vertices.
- Positive, negative, and zero-weight edges.

Negative weights are supported by the Graph structure but
are rejected by Dijkstra's algorithm.

## 4. Pseudocode

```text
DIJKSTRA(Graph, start):

    Validate the starting vertex
    Reject negative edge weights

    FOR each vertex v in Graph:
        distance[v] = infinity
        previous[v] = null

    distance[start] = 0

    Create an empty min-priority queue Q
    Insert (start, 0) into Q

    WHILE Q is not empty:

        (u, currentDistance) = ExtractMin(Q)

        IF currentDistance > distance[u]:
            CONTINUE

        FOR each edge (u, v, weight):

            newDistance = distance[u] + weight

            IF newDistance < distance[v]:

                distance[v] = newDistance
                previous[v] = u

                Insert (v, newDistance) into Q

    RETURN distance, previous, source
```

## 5. Path Reconstruction

```text
RECONSTRUCT_PATH(result, start, destination):

    IF start != result.source:
        RETURN empty path

    previous = result.previous

    IF start or destination does not exist:
        RETURN empty path

    path = empty list
    current = destination

    WHILE current is not null:

        Append current to path

        IF current equals start:
            Reverse path
            RETURN path

        current = previous[current]

    RETURN empty path
```

## 6. Complexity Analysis

Let:

- V = number of vertices.
- E = number of stored edges.

### Time Complexity

- Distance initialization: O(V)
- Negative-weight validation: O(V + E)
- Edge relaxation: O(E)
- Priority queue operations: O(E log(E + 1))

The overall time complexity is:

O(V + E log(E + 1))

For simple graphs, it is commonly expressed as:

O((V + E) log V)

### Space Complexity

- Adjacency list: O(V + E)
- Distance map: O(V)
- Previous vertex map: O(V)
- Priority queue: O(E + 1)

Overall space complexity:

O(V + E)

### Path Reconstruction Complexity

- Time: O(V)
- Space: O(V)

## 7. Testing Results

| Test Category | Passed | Total |
|---------------|--------|-------|
| Graph Tests | 6 | 6 |
| Dijkstra Tests | 12 | 12 |
| Total | 18 | 18 |

All 18 correctness tests passed successfully.

Tested cases include:

- Directed graphs.
- Undirected graphs.
- Negative weights.
- Isolated vertices.
- Empty graphs.
- Duplicate vertices.
- Shortest distances.
- Path reconstruction.
- Unreachable vertices.
- Invalid starting vertices.
- Start equals destination.
- Zero-weight edges.
- Distance updates.
- Equal-cost paths.
- Invalid path source.

## 8. Compilation and Execution

```bash
javac -d out src/Graph.java src/Dijkstra.java tests/GraphTest.java tests/DijkstraTest.java

java -cp out GraphTest

java -cp out DijkstraTest
```

## 9. Limitations

- Dijkstra's algorithm does not support negative edge weights.
- Unreachable vertices retain an infinite distance.
- Invalid starting vertices are rejected.

## 10. Integration

The shared Graph class can be used by both Dijkstra and
Bellman-Ford algorithms.

Dijkstra returns a Result object containing:

- distances: Map<String, Double>
- previous: Map<String, String>
- source: String

Experimental performance comparison and final integration
will be completed as part of the team project.
