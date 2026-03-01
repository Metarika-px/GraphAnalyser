package com.example.logistics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;

public class GraphIO {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static Graph loadGraphFromJson(String path) throws IOException {
        GraphData data = MAPPER.readValue(new File(path), GraphData.class);
        Graph graph = new Graph(data.getVertices());
        for (GraphData.Edge e : data.getEdges()) {
            graph.addEdge(e.from(), e.to());
        }
        GraphValidator.validateGraph(graph);
        return graph;
    }

    public static Graph loadGraphFromJsonResource(String resourcePath) throws IOException {
        try (var stream = GraphIO.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IOException("Ресурс не найден: " + resourcePath);
            }
            GraphData data = MAPPER.readValue(stream, GraphData.class);
            Graph graph = new Graph(data.getVertices());
            for (GraphData.Edge e : data.getEdges()) {
                graph.addEdge(e.from(), e.to());
            }
            GraphValidator.validateGraph(graph);
            return graph;
        }
    }

    public static void saveResultToJson(GraphResult result, String path) throws IOException {
        MAPPER.writeValue(new File(path), result);
    }

    public static void saveGraphToJson(Graph graph, String path) throws IOException {
        GraphData data = toGraphData(graph);
        MAPPER.writeValue(new File(path), data);
    }

    private static GraphData toGraphData(Graph graph) {
        GraphData data = new GraphData();
        data.setVertices(graph.getVertices());

        var edges = new java.util.ArrayList<GraphData.Edge>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        graph.getAdjacency().forEach((u, neighbors) -> {
            for (int v : neighbors) {
                int a = Math.min(u, v);
                int b = Math.max(u, v);
                String key = a + "-" + b;
                if (seen.add(key)) {
                    edges.add(new GraphData.Edge(a, b));
                }
            }
        });
        data.setEdges(edges);
        return data;
    }
}
