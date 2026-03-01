package com.example.logistics;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphIOTest {

    @Test
    void loadGraphFromJsonResourceWorks() throws IOException {
        Graph g = GraphIO.loadGraphFromJsonResource("/graphs/3.json");
        assertEquals(6, g.getVertices());
        assertEquals(5, g.edgeCount());
        assertEquals(5, g.maxDegree());
        assertEquals(1, g.minDegree());
    }

    @Test
    void saveGraphRoundtripJson() throws IOException {
        Graph original = GraphIO.loadGraphFromJsonResource("/graphs/1.json");
        Path tmp = Files.createTempFile("graph-rt", ".json");
        GraphIO.saveGraphToJson(original, tmp.toString());

        Graph restored = GraphIO.loadGraphFromJson(tmp.toString());
        assertEquals(original.getVertices(), restored.getVertices());
        assertEquals(original.edgeCount(), restored.edgeCount());
        Files.deleteIfExists(tmp);
    }

    @Test
    void saveGraphDoesNotDuplicateEdges() throws IOException {
        Graph g = new Graph(2);
        g.addEdge(0, 1);
        g.addEdge(1, 0);
        Path tmp = Files.createTempFile("graph-dedup", ".json");
        GraphIO.saveGraphToJson(g, tmp.toString());
        Graph restored = GraphIO.loadGraphFromJson(tmp.toString());
        assertEquals(1, restored.edgeCount());
        Files.deleteIfExists(tmp);
    }

    @Test
    void saveGraphKeepsEdgeWhenOnlyOneDirectionPresent() throws Exception {
        Graph g = new Graph(2);
        g.addEdge(0, 1);
        var field = Graph.class.getDeclaredField("adjacency");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        var adj = (java.util.Map<Integer, java.util.Set<Integer>>) field.get(g);
        adj.get(1).clear();

        Path tmp = Files.createTempFile("graph-asym", ".json");
        GraphIO.saveGraphToJson(g, tmp.toString());
        Graph restored = GraphIO.loadGraphFromJson(tmp.toString());
        assertEquals(1, restored.edgeCount());
        Files.deleteIfExists(tmp);
    }

    @Test
    void saveResultToJsonRoundtrip() throws IOException {
        GraphResult result = new GraphResult();
        result.setExactCenters(java.util.List.of(2,3));
        result.setExactRadius(3);
        result.setTreeModeUsed(true);
        result.setTreeCenters(java.util.List.of(2,3));
        result.setTreeRadius(3);

        Path tmp = Files.createTempFile("graph-result", ".json");
        GraphIO.saveResultToJson(result, tmp.toString());

        ObjectMapper mapper = new ObjectMapper();
        GraphResult read = mapper.readValue(tmp.toFile(), GraphResult.class);
        assertEquals(result.getExactCenters(), read.getExactCenters());
        assertEquals(result.getExactRadius(), read.getExactRadius());
        assertEquals(result.getTreeCenters(), read.getTreeCenters());
        assertEquals(result.getTreeRadius(), read.getTreeRadius());
        Files.deleteIfExists(tmp);
    }
}
