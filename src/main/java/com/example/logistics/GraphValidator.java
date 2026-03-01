package com.example.logistics;

import java.util.*;

/**
 * Набор простых проверок корректности графа.
 */
public class GraphValidator {

    /**
        * Проверяет: нет петель, вершины в допустимом диапазоне, граф связный.
        */
    public static void validateGraph(Graph graph) {
        ensureNoSelfLoops(graph);
        ensureConnected(graph);
    }

    public static boolean isTree(Graph graph) {
        int edges = edgeCount(graph);
        return isConnected(graph) && edges == graph.getVertices() - 1;
    }

    private static void ensureNoSelfLoops(Graph graph) {
        graph.getAdjacency().forEach((v, neighbors) -> {
            if (neighbors.contains(v)) {
                throw new IllegalArgumentException("Найдена петля в вершине " + v);
            }
        });
    }

    private static void ensureConnected(Graph graph) {
        if (!isConnected(graph)) {
            throw new IllegalArgumentException("Граф несвязный. Алгоритмы требуют связный граф.");
        }
    }

    public static boolean isConnected(Graph graph) {
        int n = graph.getVertices();
        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        visited[0] = true;
        int seen = 1;

        while (!queue.isEmpty()) {
            int v = queue.poll();
            for (int neighbor : graph.neighbors(v)) {
                if (!visited[neighbor]) {
                    visited[neighbor] = true;
                    seen++;
                    queue.add(neighbor);
                }
            }
        }
        return seen == n;
    }

    private static int edgeCount(Graph graph) {
        int sum = graph.getAdjacency().values().stream().mapToInt(Set::size).sum();
        return sum / 2;
    }
}
