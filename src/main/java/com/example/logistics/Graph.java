package com.example.logistics;

import java.util.*;

public class Graph {
    private final int vertices;
    private final Map<Integer, Set<Integer>> adjacency = new HashMap<>();

    public Graph(int vertices) {
        if (vertices <= 0) {
            throw new IllegalArgumentException("Количество вершин должно быть положительным");
        }
        this.vertices = vertices;
        for (int v = 0; v < vertices; v++) {
            adjacency.put(v, new LinkedHashSet<>());
        }
    }

    public int getVertices() {
        return vertices;
    }

    public Map<Integer, Set<Integer>> getAdjacency() {
        return Collections.unmodifiableMap(adjacency);
    }

    public void addEdge(int from, int to) {
        ensureVertex(from);
        ensureVertex(to);
        adjacency.get(from).add(to);
        adjacency.get(to).add(from);
    }

    public Set<Integer> neighbors(int v) {
        return adjacency.getOrDefault(v, Set.of());
    }

    /** Количество рёбер (для неориентированного графа каждое учитывается один раз). */
    public int edgeCount() {
        int sum = adjacency.values().stream().mapToInt(Set::size).sum();
        return sum / 2;
    }

    public int minDegree() {
        return adjacency.values().stream().mapToInt(Set::size).min().orElse(0);
    }

    public int maxDegree() {
        return adjacency.values().stream().mapToInt(Set::size).max().orElse(0);
    }

    /** Плотность = 2E / (V*(V-1)) для простого неориентированного графа. */
    public double density() {
        if (vertices <= 1) return 0.0;
        return (2.0 * edgeCount()) / (vertices * (vertices - 1));
    }

    private void ensureVertex(int v) {
        if (v < 0 || v >= vertices) {
            throw new IllegalArgumentException("Вершина вне диапазона: " + v);
        }
    }
}
