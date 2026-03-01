package com.example.logistics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class GraphAlgorithmsTest {

    @Test
    void lineGraphHasSingleCenter() {
        Graph graph = buildGraph(5, new int[][]{
                {0, 1}, {1, 2}, {2, 3}, {3, 4}
        });
        var exact = GraphAlgorithms.findCentersByBfs(graph);
        assertEquals(List.of(2), exact.centers());

        var tree = GraphAlgorithms.findCenterInTree(graph);
        assertEquals(List.of(2), tree.centers());
        assertEquals(exact.radius(), tree.radius());
    }

    @ParameterizedTest
    @MethodSource("evenPathCenters")
    void evenLengthPathHasTwoCenters(Graph graph, List<Integer> expected) {
        var exact = GraphAlgorithms.findCentersByBfs(graph);
        assertEquals(expected, exact.centers());
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> evenPathCenters() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(
                        buildGraph(4, new int[][]{{0,1},{1,2},{2,3}}),
                        List.of(1,2)
                ),
                org.junit.jupiter.params.provider.Arguments.of(
                        buildGraph(6, new int[][]{{0,1},{1,2},{2,3},{3,4},{4,5}}),
                        List.of(2,3)
                )
        );
    }

    @Test
    void cycleGraphCenter() {
        Graph graph = buildGraph(4, new int[][]{{0,1},{1,2},{2,3},{3,0}});
        var exact = GraphAlgorithms.findCentersByBfs(graph);
        assertEquals(2, exact.radius());
        assertEquals(List.of(0,1,2,3), exact.centers());
    }

    @Test
    void treeAlgorithmMatchesExactOnTree() {
        Graph tree = buildGraph(5, new int[][]{{0,1},{1,2},{2,3},{2,4}});
        var exact = GraphAlgorithms.findCentersByBfs(tree);
        var treeRes = GraphAlgorithms.findCenterInTree(tree);
        assertEquals(exact.centers(), treeRes.centers());
        assertEquals(exact.radius(), treeRes.radius());
    }

    @Test
    void farthestVertexDistanceAndPathOrder() {
        Graph path = buildGraph(4, new int[][]{{0,1},{1,2},{2,3}});
        var far = GraphAlgorithms.farthestVertex(path, 0);
        assertEquals(3, far.distance());
        var restored = GraphAlgorithms.restorePath(far.parents(), 0, far.vertex());
        assertEquals(List.of(0,1,2,3), restored);
        assertEquals(-1, far.parents()[0]); 
    }

    private static Graph buildGraph(int vertices, int[][] edges) {
        Graph g = new Graph(vertices);
        for (int[] e : edges) {
            g.addEdge(e[0], e[1]);
        }
        GraphValidator.validateGraph(g);
        return g;
    }
}
