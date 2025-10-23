package com.example.algorithmvisualizer.algorithms.graph;

import com.example.algorithmvisualizer.core.DataModel;
import com.example.algorithmvisualizer.core.GraphModel;
import com.example.algorithmvisualizer.core.VisualizerAlgorithm;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Implementation of the breadth-first search algorithm for visualization.
 */
public class BFSVisualizer implements VisualizerAlgorithm {
    private GraphModel graphModel;
    private Queue<GraphModel.Vertex> queue;
    private GraphModel.Vertex startVertex;
    private GraphModel.Vertex currentVertex;
    
    @Override
    public String getName() {
        return "Breadth-First Search";
    }
    
    @Override
    public void initialize(DataModel model) {
        if (!(model instanceof GraphModel)) {
            throw new IllegalArgumentException("BFS requires a GraphModel");
        }
        
        this.graphModel = (GraphModel) model;
        
        // Reset the model's visited state
        graphModel.resetStates();
        
        // Choose the first node as the start node
        if (!graphModel.getVertices().isEmpty()) {
            startVertex = graphModel.getVertices().get(0);
            queue = new LinkedList<>();
            queue.offer(startVertex);
            
            // Mark the start node as highlighted but not visited yet
            startVertex.state = GraphModel.VISITED;
        }
    }
    
    @Override
    public boolean step() {
        if (queue == null || queue.isEmpty()) {
            return false; // Algorithm is complete
        }
        
        // Get the next node from the queue
        currentVertex = queue.poll();
        
        // Skip if already visited (except the start vertex which was marked visited in initialize)
        if (currentVertex.state == GraphModel.VISITED && currentVertex != startVertex) {
            return !queue.isEmpty();
        }
        
        // Mark as visited
        currentVertex.state = GraphModel.VISITED;
        
        // Add all unvisited neighbors to the queue
        for (GraphModel.Edge edge : getEdgesFrom(currentVertex)) {
            GraphModel.Vertex neighbor = edge.target;
            
            if (neighbor.state != GraphModel.VISITED && !isInQueue(neighbor)) {
                queue.offer(neighbor);
                
                // Highlight the edge
                edge.isPath = true;
            }
        }
        
        return true;
    }
    
    /**
     * Checks if a vertex is in the queue.
     */
    private boolean isInQueue(GraphModel.Vertex vertex) {
        for (GraphModel.Vertex v : queue) {
            if (v.equals(vertex)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Gets all edges originating from a vertex.
     */
    private Iterable<GraphModel.Edge> getEdgesFrom(GraphModel.Vertex vertex) {
        LinkedList<GraphModel.Edge> outgoingEdges = new LinkedList<>();
        for (GraphModel.Edge edge : graphModel.getEdges()) {
            if (edge.source.equals(vertex)) {
                outgoingEdges.add(edge);
            }
        }
        return outgoingEdges;
    }
    
    @Override
    public void reset() {
        if (graphModel != null) {
            // Reset the graph
            graphModel.resetStates();
            
            // Reinitialize the algorithm
            if (!graphModel.getVertices().isEmpty()) {
                startVertex = graphModel.getVertices().get(0);
                queue = new LinkedList<>();
                queue.offer(startVertex);
                startVertex.state = GraphModel.VISITED;
            }
        }
    }
} 