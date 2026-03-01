package com.example.logistics;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphDataResultTest {

    @Test
    void graphDataSettersWork() {
        GraphData data = new GraphData();
        data.setVertices(3);
        data.setEdges(List.of(new GraphData.Edge(0, 1), new GraphData.Edge(1, 2)));
        assertEquals(3, data.getVertices());
        assertEquals(2, data.getEdges().size());
    }

    @Test
    void graphResultSettersWork() {
        GraphResult r = new GraphResult();
        r.setExactCenters(List.of(1));
        r.setExactRadius(2);
        r.setTreeModeUsed(true);
        r.setTreeCenters(List.of(1, 2));
        r.setTreeRadius(2);

        assertEquals(List.of(1), r.getExactCenters());
        assertEquals(2, r.getExactRadius());
        assertEquals(List.of(1, 2), r.getTreeCenters());
        assertEquals(2, r.getTreeRadius());
        assertEquals(true, r.isTreeModeUsed());
        r.setTreeModeUsed(false);
        assertEquals(false, r.isTreeModeUsed());
    }
}
