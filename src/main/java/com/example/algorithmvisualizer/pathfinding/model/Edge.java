package com.example.algorithmvisualizer.pathfinding.model;

import java.util.Objects;

/**
 * Represents an edge connecting two vertices in the graph
 */
public class Edge {
    private final Vertex source;
    private final Vertex target;
    private final double weight;
    private boolean isPath;
    
    public Edge(Vertex source, Vertex target) {
        this(source, target, 1.0);
    }
    
    public Edge(Vertex source, Vertex target, double weight) {
        this.source = source;
        this.target = target;
        this.weight = weight;
        this.isPath = false;
    }
    
    public Vertex getSource() {
        return source;
    }
    
    public Vertex getTarget() {
        return target;
    }
    
    public double getWeight() {
        return weight;
    }
    
    public boolean isPath() {
        return isPath;
    }
    
    public void setPath(boolean path) {
        isPath = path;
    }
    
    /**
     * Given one endpoint, returns the other endpoint
     */
    public Vertex getOtherVertex(Vertex vertex) {
        if (vertex.equals(source)) {
            return target;
        } else if (vertex.equals(target)) {
            return source;
        } else {
            throw new IllegalArgumentException("Vertex is not an endpoint of this edge");
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Edge edge = (Edge) o;
        return Double.compare(edge.weight, weight) == 0 &&
               ((Objects.equals(source, edge.source) && Objects.equals(target, edge.target)) ||
                (Objects.equals(source, edge.target) && Objects.equals(target, edge.source)));
    }
    
    @Override
    public int hashCode() {
        // Order-independent hash code for undirected edge
        return Objects.hash(
            Math.min(source.hashCode(), target.hashCode()),
            Math.max(source.hashCode(), target.hashCode()),
            weight
        );
    }
    
    @Override
    public String toString() {
        return source + " -- " + target + " (" + weight + ")";
    }
} 