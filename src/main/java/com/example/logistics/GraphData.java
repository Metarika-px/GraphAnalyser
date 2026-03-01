package com.example.logistics;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO для чтения/записи графа в JSON.
 */
public class GraphData {
    private int vertices;
    private List<Edge> edges = new ArrayList<>();

    public GraphData() {
    }

    public GraphData(int vertices, List<Edge> edges) {
        this.vertices = vertices;
        this.edges = edges;
    }

    public int getVertices() {
        return vertices;
    }

    public void setVertices(int vertices) {
        this.vertices = vertices;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public void setEdges(List<Edge> edges) {
        this.edges = edges;
    }

    public record Edge(int from, int to) { }
}
