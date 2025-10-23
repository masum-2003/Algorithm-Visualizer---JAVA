package com.example.algorithmvisualizer.algorithms.graph;

import com.example.algorithmvisualizer.core.DataModel;
import com.example.algorithmvisualizer.core.GraphModel;
import com.example.algorithmvisualizer.core.VisualizerAlgorithm;

import java.util.*;

/**
 * Implementation of Depth-First Search for graph visualization.
 */
public class DFSVisualizer implements VisualizerAlgorithm {
    private GraphModel graphModel;
    private Stack<GraphModel.Vertex> stack;
    private Set<GraphModel.Vertex> visited;
    private List<GraphModel.Edge> discoveryEdges;
    private boolean algorithmComplete = false;
    
    @Override
    public String getName() {
        return "Depth-First Search";
    }
    
    @Override
    public void initialize(DataModel model) {
        if (!(model instanceof GraphModel)) {
            throw new IllegalArgumentException("DFS requires a GraphModel");
        }
        
        this.graphModel = (GraphModel) model;
        this.stack = new Stack<>();
        this.visited = new HashSet<>();
        this.discoveryEdges = new ArrayList<>();
        this.algorithmComplete = false;
        
        // Reset vertex states
        for (GraphModel.Vertex vertex : graphModel.getVertices()) {
            if (vertex != graphModel.getStartVertex() && vertex != graphModel.getEndVertex()) {
                vertex.state = GraphModel.NORMAL;
            }
        }
        
        // Reset edge states
        for (GraphModel.Edge edge : graphModel.getEdges()) {
            edge.isPath = false;
        }
        
        // Start at the start vertex
        GraphModel.Vertex startVertex = graphModel.getStartVertex();
        if (startVertex != null) {
            stack.push(startVertex);
        }
    }
    
    @Override
    public boolean step() {
        if (algorithmComplete || stack.isEmpty()) {
            algorithmComplete = true;
            return false;
        }
        
        GraphModel.Vertex current = stack.pop();
        
        // If already visited, just continue
        if (visited.contains(current)) {
            return !stack.isEmpty();
        }
        
        // Mark as visited
        visited.add(current);
        if (current != graphModel.getStartVertex() && current != graphModel.getEndVertex()) {
            current.state = GraphModel.VISITED;
        }
        
        // Check if we've reached the end
        if (current == graphModel.getEndVertex()) {
            algorithmComplete = true;
            return false;
        }
        
        // Find all neighbors
        List<GraphModel.Edge> edges = findEdgesFrom(current);
        for (GraphModel.Edge edge : edges) {
            GraphModel.Vertex target = (edge.source == current) ? edge.target : edge.source;
            
            if (!visited.contains(target)) {
                stack.push(target);
                discoveryEdges.add(edge);
                edge.isPath = true;
            }
        }
        
        return true;
    }
    
    /**
     * Find all edges connected to a vertex.
     */
    private List<GraphModel.Edge> findEdgesFrom(GraphModel.Vertex vertex) {
        List<GraphModel.Edge> connectedEdges = new ArrayList<>();
        
        for (GraphModel.Edge edge : graphModel.getEdges()) {
            if (edge.source == vertex || edge.target == vertex) {
                connectedEdges.add(edge);
            }
        }
        
        return connectedEdges;
    }
    
    @Override
    public void reset() {
        if (graphModel != null) {
            initialize(graphModel);
        }
    }
} 