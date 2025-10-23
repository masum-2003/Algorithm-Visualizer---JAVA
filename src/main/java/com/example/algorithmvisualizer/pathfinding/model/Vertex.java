package com.example.algorithmvisualizer.pathfinding.model;

import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a vertex in the graph for pathfinding algorithms
 */
public class Vertex {
    private final String id;
    private Point2D position;
    private final List<Edge> edges;
    
    // Algorithm states
    private boolean isVisited;
    private boolean isPath;
    private boolean isStart;
    private boolean isEnd;
    private boolean isFrontier;
    private double gScore; // Cost from start
    private double fScore; // Estimated total cost
    private Vertex parent; // For path reconstruction
    
    public Vertex(String id, double x, double y) {
        this.id = id;
        this.position = new Point2D(x, y);
        this.edges = new ArrayList<>();
        reset();
    }
    
    public void reset() {
        this.isVisited = false;
        this.isPath = false;
        this.isFrontier = false;
        this.gScore = Double.POSITIVE_INFINITY;
        this.fScore = Double.POSITIVE_INFINITY;
        this.parent = null;
    }
    
    public void resetPath() {
        this.isVisited = false;
        this.isPath = false;
        this.isFrontier = false;
    }
    
    public void addEdge(Edge edge) {
        if (!edges.contains(edge)) {
            edges.add(edge);
        }
    }
    
    public void removeEdge(Edge edge) {
        edges.remove(edge);
    }
    
    public List<Edge> getEdges() {
        return new ArrayList<>(edges);
    }
    
    public String getId() {
        return id;
    }
    
    public Point2D getPosition() {
        return position;
    }
    
    public void setPosition(double x, double y) {
        this.position = new Point2D(x, y);
    }
    
    public double getX() {
        return position.getX();
    }
    
    public double getY() {
        return position.getY();
    }
    
    public boolean isVisited() {
        return isVisited;
    }
    
    public void setVisited(boolean visited) {
        isVisited = visited;
    }
    
    public boolean isPath() {
        return isPath;
    }
    
    public void setPath(boolean path) {
        isPath = path;
    }
    
    public boolean isStart() {
        return isStart;
    }
    
    public void setStart(boolean start) {
        isStart = start;
    }
    
    public boolean isEnd() {
        return isEnd;
    }
    
    public void setEnd(boolean end) {
        isEnd = end;
    }
    
    public boolean isFrontier() {
        return isFrontier;
    }
    
    public void setFrontier(boolean frontier) {
        isFrontier = frontier;
    }
    
    public double getGScore() {
        return gScore;
    }
    
    public void setGScore(double gScore) {
        this.gScore = gScore;
    }
    
    public double getFScore() {
        return fScore;
    }
    
    public void setFScore(double fScore) {
        this.fScore = fScore;
    }
    
    public Vertex getParent() {
        return parent;
    }
    
    public void setParent(Vertex parent) {
        this.parent = parent;
    }
    
    @Override
    public String toString() {
        return id;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vertex vertex = (Vertex) o;
        return Objects.equals(id, vertex.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
} 