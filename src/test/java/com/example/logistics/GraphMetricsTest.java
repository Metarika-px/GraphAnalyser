package com.example.logistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GraphMetricsTest {

    @Test
    void densityAndDegreesForStar() {
        Graph star = new Graph(6);
        for (int i = 1; i < 6; i++) {
            star.addEdge(0, i);
        }
        assertEquals(5, star.edgeCount());
        assertEquals(5, star.maxDegree());
        assertEquals(1, star.minDegree());
        double expectedDensity = (2.0 * 5) / (6 * 5);
        assertEquals(expectedDensity, star.density(), 1e-6);
    }

    @Test
    void densityForSingleVertexIsZero() {
        Graph g = new Graph(1);
        assertEquals(0.0, g.density());
    }

    @Test
    void addEdgeChecksFromVertexRange() {
        Graph g = new Graph(2);
        assertEquals(2, g.getVertices());
        assertThrows(IllegalArgumentException.class, () -> g.addEdge(2, 1));
    }
}
