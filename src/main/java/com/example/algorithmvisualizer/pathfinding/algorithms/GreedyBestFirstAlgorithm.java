package com.example.algorithmvisualizer.pathfinding.algorithms;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;

import java.util.*;

/**
 * Implementation of Greedy Best-First Search algorithm for pathfinding
 * Uses heuristic (straight-line distance) to find path
 */
public class GreedyBestFirstAlgorithm extends PathfindingAlgorithm {
    private PriorityQueue<Vertex> openSet;
    private Set<String> closedSet;
    private Map<String, Double> heuristicMap;
    private boolean isInitialized = false;
    private Vertex current = null;
    private boolean pathFound = false;
    
    public GreedyBestFirstAlgorithm(Graph graph) {
        super(graph);
        this.heuristicMap = new HashMap<>();
    }
    
    @Override
    public void initialize() {
        // Reset algorithm state
        if (isInitialized) {
            reset();
        }
        
        // Initialize data structures
        openSet = new PriorityQueue<>(Comparator.comparingDouble(v -> heuristicMap.getOrDefault(v.getId(), Double.POSITIVE_INFINITY)));
        closedSet = new HashSet<>();
        heuristicMap = new HashMap<>();
        
        Vertex startVertex = graph.getStartVertex();
        Vertex endVertex = graph.getEndVertex();
        
        if (startVertex == null || endVertex == null) {
            return;
        }
        
        // For all vertices, calculate heuristic (straight-line distance to goal)
        for (Vertex vertex : graph.getVertices()) {
            double heuristic = calculateHeuristic(vertex, endVertex);
            heuristicMap.put(vertex.getId(), heuristic);
        }
        
        // Add start vertex to open set
        startVertex.setVisited(true);
        openSet.add(startVertex);
        isInitialized = true;
    }
    
    @Override
    public boolean step() {
        if (!isInitialized || openSet.isEmpty() || pathFound) {
            return false;
        }
        
        // Get vertex with lowest heuristic value
        current = openSet.poll();
        
        if (current == null) {
            return false;
        }
        
        // Mark as visited and add to closed set
        current.setVisited(true);
        closedSet.add(current.getId());
        
        // Check if we reached the goal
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
                "Path found! Greedy BFS may not find the shortest path. " + 
                "Length: " + (path.size() - 1) + " steps."
            ));
            
            isRunning = false;
            return false;
        }
        
        // Get neighbors
        List<Vertex> neighbors = graph.getNeighbors(current);
        List<Vertex> updatedVertices = new ArrayList<>();
        List<Edge> updatedEdges = new ArrayList<>();
        
        updatedVertices.add(current);
        
        StringBuilder description = new StringBuilder();
        description.append("Visiting vertex ").append(current.getId())
                 .append(" (h=").append(String.format("%.1f", heuristicMap.get(current.getId())))
                 .append("). ");
        
        if (neighbors.isEmpty()) {
            description.append("No unvisited neighbors.");
        } else {
            description.append("Neighbors: ");
            
            for (Vertex neighbor : neighbors) {
                if (!closedSet.contains(neighbor.getId())) {
                    // Set parent for path reconstruction
                    if (neighbor.getParent() == null) {
                        neighbor.setParent(current);
                    }
                    
                    if (!containsVertex(openSet, neighbor)) {
                        // Add to open set
                        openSet.add(neighbor);
                        neighbor.setFrontier(true);
                        
                        updatedVertices.add(neighbor);
                        
                        // Add edge to updated edges
                        Edge edge = graph.getEdge(current, neighbor);
                        if (edge != null) {
                            updatedEdges.add(edge);
                        }
                        
                        description.append(neighbor.getId())
                                 .append("(h=").append(String.format("%.1f", heuristicMap.get(neighbor.getId())))
                                 .append(") ");
                    }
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
        openSet = null;
        closedSet = null;
        current = null;
        pathFound = false;
        isInitialized = false;
        isRunning = false;
    }
    
    /**
     * Calculate heuristic (straight-line distance) between two vertices
     */
    private double calculateHeuristic(Vertex from, Vertex to) {
        return Math.sqrt(
            Math.pow(from.getX() - to.getX(), 2) +
            Math.pow(from.getY() - to.getY(), 2)
        );
    }
    
    /**
     * Check if priority queue contains vertex
     */
    private boolean containsVertex(PriorityQueue<Vertex> queue, Vertex vertex) {
        for (Vertex v : queue) {
            if (v.getId().equals(vertex.getId())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get a copy of the heuristic map for display
     */
    public Map<String, Double> getHeuristicMap() {
        return new HashMap<>(heuristicMap);
    }
} 