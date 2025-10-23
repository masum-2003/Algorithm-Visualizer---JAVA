package com.example.algorithmvisualizer.pathfinding.algorithms;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base class for all pathfinding algorithms
 */
public abstract class PathfindingAlgorithm {
    protected final Graph graph;
    protected final List<Consumer<AlgorithmStep>> stepCallbacks = new ArrayList<>();
    protected boolean isRunning = false;
    
    public PathfindingAlgorithm(Graph graph) {
        this.graph = graph;
    }
    
    /**
     * Execute a single step of the algorithm
     * @return true if the algorithm should continue, false if it's done
     */
    public abstract boolean step();
    
    /**
     * Run the algorithm to completion
     * @return list of vertices in the path if found, empty list otherwise
     */
    public abstract List<Vertex> run();
    
    /**
     * Initialize the algorithm
     */
    public abstract void initialize();
    
    /**
     * Reset the algorithm state
     */
    public void reset() {
        graph.resetPath();
        isRunning = false;
    }
    
    /**
     * Add a callback that will be called on each step of the algorithm
     * @param callback function that takes the current algorithm step
     */
    public void addStepCallback(Consumer<AlgorithmStep> callback) {
        stepCallbacks.add(callback);
    }
    
    /**
     * Notify all callbacks of the current step
     * @param step current algorithm step
     */
    protected void notifyStepCallbacks(AlgorithmStep step) {
        for (Consumer<AlgorithmStep> callback : stepCallbacks) {
            callback.accept(step);
        }
    }
    
    /**
     * Reconstruct the path from start to end
     * @param current the end vertex
     * @return list of vertices in the path
     */
    protected List<Vertex> reconstructPath(Vertex current) {
        List<Vertex> path = new ArrayList<>();
        Vertex previous = null;
        
        while (current != null) {
            current.setPath(true);
            path.add(current);
            
            // Also mark edges along the path
            if (previous != null) {
                Edge edge = graph.getEdge(current, previous);
                if (edge != null) {
                    edge.setPath(true);
                }
            }
            
            previous = current;
            current = current.getParent();
        }
        
        Collections.reverse(path);
        return path;
    }
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public void setRunning(boolean running) {
        isRunning = running;
    }
    
    /**
     * Represents one step of the algorithm for visualization
     */
    public static class AlgorithmStep {
        private final List<Vertex> updatedVertices;
        private final List<Edge> updatedEdges;
        private final Vertex currentVertex;
        private final String description;
        
        public AlgorithmStep(Vertex currentVertex, List<Vertex> updatedVertices, List<Edge> updatedEdges, String description) {
            this.currentVertex = currentVertex;
            this.updatedVertices = updatedVertices;
            this.updatedEdges = updatedEdges;
            this.description = description;
        }
        
        public List<Vertex> getUpdatedVertices() {
            return updatedVertices;
        }
        
        public List<Edge> getUpdatedEdges() {
            return updatedEdges;
        }
        
        public Vertex getCurrentVertex() {
            return currentVertex;
        }
        
        public String getDescription() {
            return description;
        }
    }
} 