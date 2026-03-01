package com.example.logistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GraphValidatorTest {

    @Test
    void disconnectedGraphFailsValidation() {
        Graph g = new Graph(4);
        g.addEdge(0, 1);
        g.addEdge(2, 3);
        assertThrows(IllegalArgumentException.class, () -> GraphValidator.validateGraph(g));
    }

    @Test
    void selfLoopFailsValidation() {
        Graph g = new Graph(2);
        g.addEdge(0, 0);
        assertThrows(IllegalArgumentException.class, () -> GraphValidator.validateGraph(g));
    }

    @Test
    void vertexOutOfRangeFails() {
        Graph g = new Graph(3);
        assertThrows(IllegalArgumentException.class, () -> g.addEdge(0, 3));
    }

    @Test
    void badJsonThrowsIOException() throws java.io.IOException {
        java.nio.file.Path tmp = java.nio.file.Files.createTempFile("bad-graph", ".json");
        java.nio.file.Files.writeString(tmp, "{ invalid json ]");
        assertThrows(java.io.IOException.class, () -> GraphIO.loadGraphFromJson(tmp.toString()));
        java.nio.file.Files.deleteIfExists(tmp);
    }

    @Test
    void isTreeFalseWhenHasCycle() {
        Graph g = new Graph(3);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 0);
        assertEquals(false, GraphValidator.isTree(g));
    }

    @Test
    void isTreeTrueForTree() {
        Graph g = new Graph(4);
        g.addEdge(0,1);
        g.addEdge(1,2);
        g.addEdge(1,3);
        assertEquals(true, GraphValidator.isTree(g));
    }

    @Test
    void isTreeConnectedSingleVertex() {
        Graph g = new Graph(1);
        GraphValidator.validateGraph(g);
    }

    @Test
    void selfLoopSingleVertexFailsValidation() {
        Graph g = new Graph(1);
        g.addEdge(0, 0);
        assertThrows(IllegalArgumentException.class, () -> GraphValidator.validateGraph(g));
    }

    @Test
    void zeroVerticesNotAllowed() {
        assertThrows(IllegalArgumentException.class, () -> new Graph(0));
    }
}
