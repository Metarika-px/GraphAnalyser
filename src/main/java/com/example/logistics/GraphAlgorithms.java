package com.example.logistics;

import java.util.*;

/**
 * Алгоритмы поиска центра графа.
 * Центр = вершина(ы) с минимальным эксцентриситетом (максимальное расстояние до остальных минимально).
 */
public class GraphAlgorithms {

    public record CenterResult(List<Integer> centers, int radius) {}

    /**
     * Полный перебор эксцентриситетов через BFS из каждой вершины.
     * Работает для любого связного невзвешенного графа.
     */
    public static CenterResult findCentersByBfs(Graph graph) {
        int n = graph.getVertices();
        int bestEcc = Integer.MAX_VALUE;
        List<Integer> centers = new ArrayList<>();

        for (int start = 0; start < n; start++) {
            int ecc = bfsEccentricity(graph, start);
            if (ecc < bestEcc) {
                bestEcc = ecc;
                centers.clear();
                centers.add(start);
            } else if (ecc == bestEcc) {
                centers.add(start);
            }
        }
        return new CenterResult(centers, bestEcc);
    }

    /**
     * Двойной BFS для дерева: находим диаметр и возвращаем середину диаметра.
     * Работает корректно только если граф — дерево.
     */
    public static CenterResult findCenterInTree(Graph tree) {
        int first = farthestVertex(tree, 0).vertex();
        FarthestResult second = farthestVertex(tree, first);

        List<Integer> diameterPath = restorePath(second.parents(), first, second.vertex());
        int diameterLength = second.distance();

        List<Integer> centers = new ArrayList<>();
        if (diameterLength % 2 == 0) {
            centers.add(diameterPath.get(diameterLength / 2));
        } else {
            centers.add(diameterPath.get(diameterLength / 2));
            centers.add(diameterPath.get(diameterLength / 2 + 1));
        }
        Collections.sort(centers);
        int radius = (diameterLength + 1) / 2;
        return new CenterResult(centers, radius);
    }

    private static int bfsEccentricity(Graph graph, int start) {
        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[graph.getVertices()];
        int[] dist = new int[graph.getVertices()];

        queue.add(start);
        visited[start] = true;

        int farthest = 0;
        while (!queue.isEmpty()) {
            int v = queue.poll();
            farthest = Math.max(farthest, dist[v]);
            for (int neighbor : graph.neighbors(v)) {
                if (!visited[neighbor]) {
                    visited[neighbor] = true;
                    dist[neighbor] = dist[v] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return farthest;
    }

    record FarthestResult(int vertex, int distance, int[] parents) {}

    /**
     * BFS для поиска самой удалённой вершины от start.
     */
    static FarthestResult farthestVertex(Graph graph, int start) {
        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[graph.getVertices()];
        int[] dist = new int[graph.getVertices()];
        int[] parent = new int[graph.getVertices()];
        Arrays.fill(parent, -1);

        queue.add(start);
        visited[start] = true;

        int farthest = start;
        while (!queue.isEmpty()) {
            int v = queue.poll();
            farthest = v;
            for (int neighbor : graph.neighbors(v)) {
                if (!visited[neighbor]) {
                    visited[neighbor] = true;
                    parent[neighbor] = v;
                    dist[neighbor] = dist[v] + 1;
                    queue.add(neighbor);
                }
            }
        }
        return new FarthestResult(farthest, dist[farthest], parent);
    }

    /**
     * Восстанавливаем путь между двумя концами диаметра по массиву родителей.
     */
    static List<Integer> restorePath(int[] parents, int start, int end) {
        List<Integer> path = new ArrayList<>();
        int current = end;
        while (current != -1) {
            path.add(current);
            if (current == start) break;
            current = parents[current];
        }
        Collections.reverse(path);
        return path;
    }
}
