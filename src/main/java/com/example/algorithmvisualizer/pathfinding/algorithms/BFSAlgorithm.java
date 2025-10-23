package com.example.algorithmvisualizer.pathfinding.algorithms;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;

import java.util.*;

/**
 * Implementation of Breadth-First Search algorithm for pathfinding
 */
public class BFSAlgorithm extends PathfindingAlgorithm {
    private Queue<Vertex> queue;
    private Set<String> visited;
    private boolean isInitialized = false;
    private Vertex current = null;
    private boolean pathFound = false;
    
    public BFSAlgorithm(Graph graph) {
        super(graph);
    }
    
    @Override
    public void initialize() {
        // Reset algorithm state
        if (isInitialized) {
            reset();
        }
        
        // Set up initial values
        queue = new LinkedList<>();
        visited = new HashSet<>();
        
        Vertex start = graph.getStartVertex();
        if (start != null) {
            // Mark start as visited and add to queue
            start.setVisited(true);
            queue.add(start);
            isInitialized = true;
        }
    }
    
    @Override
    public boolean step() {
        if (!isInitialized || queue.isEmpty() || pathFound) {
            return false;
        }
        
        // Get the next vertex from the queue
        current = queue.poll();
        
        if (current == null) {
            return false;
        }
        
        // Check if we found the end vertex
        if (current.isEnd()) {
            List<Vertex> path = reconstructPath(current);
            pathFound = true;
            
            // Notify step callbacks
            List<Vertex> updatedVertices = new ArrayList<>(path);
            List<Edge> updatedEdges = new ArrayList<>();
            
            for (int i = 0; i < path.size() - 1; i++) {
                Edge edge = graph.getEdge(path.get(i), path.get(i + 1));
                if (edge != null) {
                    updatedEdges.add(edge);
                }
            }
            
            notifyStepCallbacks(new AlgorithmStep(
                current,
                updatedVertices,
                updatedEdges,
                "Path found! Distance: " + (path.size() - 1) + " steps."
            ));
            
            isRunning = false;
            return false;
        }
        
        // Mark current vertex as visited
        current.setVisited(true);
        visited.add(current.getId());
        
        // Add neighbors to the queue
        List<Vertex> neighbors = graph.getNeighbors(current);
        List<Vertex> updatedVertices = new ArrayList<>();
        List<Edge> updatedEdges = new ArrayList<>();
        
        updatedVertices.add(current);
        
        StringBuilder description = new StringBuilder();
        description.append("Visiting vertex ").append(current.getId()).append(". ");
        
        if (neighbors.isEmpty()) {
            description.append("No unvisited neighbors.");
        } else {
            description.append("Neighbors: ");
            
            for (Vertex neighbor : neighbors) {
                if (!visited.contains(neighbor.getId()) && !queue.contains(neighbor)) {
                    // Set the parent for path reconstruction
                    neighbor.setParent(current);
                    
                    // Add to queue and mark as frontier
                    queue.add(neighbor);
                    neighbor.setFrontier(true);
                    
                    // Add to updated vertices
                    updatedVertices.add(neighbor);
                    
                    // Add edge to updated edges
                    Edge edge = graph.getEdge(current, neighbor);
                    if (edge != null) {
                        updatedEdges.add(edge);
                    }
                    
                    description.append(neighbor.getId()).append(" ");
                }
            }
        }
        
        // Notify step callbacks
        notifyStepCallbacks(new AlgorithmStep(
            current,
            updatedVertices,
            updatedEdges,
            description.toString()
        ));
        
        return true;
    }
    
    @Override
    public List<Vertex> run() {
        initialize();
        
        while (step()) {
            // Continue stepping until done
        }
        
        if (pathFound && current != null && current.isEnd()) {
            return reconstructPath(current);
        }
        
        return Collections.emptyList();
    }
    
    @Override
    public void reset() {
        super.reset();
        queue = new LinkedList<>();
        visited = new HashSet<>();
        current = null;
        pathFound = false;
        isInitialized = false;
        isRunning = false;
    }
} 