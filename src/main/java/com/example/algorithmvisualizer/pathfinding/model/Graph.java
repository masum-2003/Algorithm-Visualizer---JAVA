package com.example.algorithmvisualizer.pathfinding.model;

import java.util.*;

/**
 * Represents a graph for pathfinding algorithms
 */
public class Graph {
    private final Map<String, Vertex> vertices;
    private final Set<Edge> edges;
    private Vertex startVertex;
    private Vertex endVertex;
    
    public Graph() {
        this.vertices = new HashMap<>();
        this.edges = new HashSet<>();
    }
    
    /**
     * Add a vertex to the graph
     */
    public Vertex addVertex(String id, double x, double y) {
        Vertex vertex = new Vertex(id, x, y);
        vertices.put(id, vertex);
        return vertex;
    }
    
    /**
     * Add an edge between two vertices
     */
    public Edge addEdge(String sourceId, String targetId) {
        return addEdge(sourceId, targetId, 1.0);
    }
    
    /**
     * Add a weighted edge between two vertices
     */
    public Edge addEdge(String sourceId, String targetId, double weight) {
        Vertex source = vertices.get(sourceId);
        Vertex target = vertices.get(targetId);
        
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source or target vertex not found in graph");
        }
        
        Edge edge = new Edge(source, target, weight);
        edges.add(edge);
        
        // Add edge to both vertices
        source.addEdge(edge);
        target.addEdge(edge);
        
        return edge;
    }
    
    /**
     * Remove a vertex and all its connected edges
     */
    public void removeVertex(String id) {
        Vertex vertex = vertices.get(id);
        if (vertex == null) return;
        
        // Remove all edges connected to this vertex
        List<Edge> edgesToRemove = new ArrayList<>(vertex.getEdges());
        for (Edge edge : edgesToRemove) {
            removeEdge(edge);
        }
        
        // Remove the vertex
        vertices.remove(id);
        
        // Reset start/end vertices if needed
        if (vertex.equals(startVertex)) {
            startVertex = null;
        }
        if (vertex.equals(endVertex)) {
            endVertex = null;
        }
    }
    
    /**
     * Remove an edge from the graph
     */
    public void removeEdge(Edge edge) {
        if (edge == null) return;
        
        edges.remove(edge);
        
        // Remove edge from both vertices
        edge.getSource().removeEdge(edge);
        edge.getTarget().removeEdge(edge);
    }
    
    /**
     * Get all vertices adjacent to the given vertex
     */
    public List<Vertex> getNeighbors(Vertex vertex) {
        List<Vertex> neighbors = new ArrayList<>();
        for (Edge edge : vertex.getEdges()) {
            neighbors.add(edge.getOtherVertex(vertex));
        }
        return neighbors;
    }
    
    /**
     * Get the edge between two vertices
     */
    public Edge getEdge(Vertex source, Vertex target) {
        for (Edge edge : source.getEdges()) {
            if (edge.getSource().equals(target) || edge.getTarget().equals(target)) {
                return edge;
            }
        }
        return null;
    }
    
    /**
     * Get the weight of the edge between two vertices
     */
    public double getEdgeWeight(Vertex source, Vertex target) {
        Edge edge = getEdge(source, target);
        return edge != null ? edge.getWeight() : Double.POSITIVE_INFINITY;
    }
    
    /**
     * Set the start vertex
     */
    public void setStartVertex(String id) {
        if (startVertex != null) {
            startVertex.setStart(false);
        }
        
        startVertex = vertices.get(id);
        if (startVertex != null) {
            startVertex.setStart(true);
            if (startVertex.equals(endVertex)) {
                endVertex.setEnd(false);
                endVertex = null;
            }
        }
    }
    
    /**
     * Set the end vertex
     */
    public void setEndVertex(String id) {
        if (endVertex != null) {
            endVertex.setEnd(false);
        }
        
        endVertex = vertices.get(id);
        if (endVertex != null) {
            endVertex.setEnd(true);
            if (endVertex.equals(startVertex)) {
                startVertex.setStart(false);
                startVertex = null;
            }
        }
    }
    
    /**
     * Reset the path state of all vertices and edges
     */
    public void resetPath() {
        for (Vertex vertex : vertices.values()) {
            vertex.resetPath();
        }
        
        for (Edge edge : edges) {
            edge.setPath(false);
        }
    }
    
    /**
     * Reset all algorithm state information
     */
    public void reset() {
        for (Vertex vertex : vertices.values()) {
            vertex.reset();
        }
        
        for (Edge edge : edges) {
            edge.setPath(false);
        }
    }
    
    /**
     * Get a vertex by ID
     */
    public Vertex getVertex(String id) {
        return vertices.get(id);
    }
    
    /**
     * Get all vertices in the graph
     */
    public Collection<Vertex> getVertices() {
        return vertices.values();
    }
    
    /**
     * Get all edges in the graph
     */
    public Set<Edge> getEdges() {
        return new HashSet<>(edges);
    }
    
    /**
     * Get the start vertex
     */
    public Vertex getStartVertex() {
        return startVertex;
    }
    
    /**
     * Get the end vertex
     */
    public Vertex getEndVertex() {
        return endVertex;
    }
    
    /**
     * Create a sample graph
     */
    public static Graph createExampleGraph() {
        Graph graph = new Graph();
        
        // Add vertices
        graph.addVertex("A", 100, 100);
        graph.addVertex("B", 300, 100);
        graph.addVertex("C", 500, 100);
        graph.addVertex("D", 100, 300);
        graph.addVertex("E", 300, 300);
        graph.addVertex("F", 500, 300);
        
        // Add edges
        graph.addEdge("A", "B");
        graph.addEdge("B", "C");
        graph.addEdge("A", "D");
        graph.addEdge("B", "E");
        graph.addEdge("C", "F");
        graph.addEdge("D", "E");
        graph.addEdge("E", "F");
        
        // Set start and end vertices
        graph.setStartVertex("A");
        graph.setEndVertex("F");
        
        return graph;
    }
} 