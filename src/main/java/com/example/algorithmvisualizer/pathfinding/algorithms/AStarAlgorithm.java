package com.example.algorithmvisualizer.pathfinding.algorithms;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;

import java.util.*;

/**
 * Implementation of A* algorithm for pathfinding
 */
public class AStarAlgorithm extends PathfindingAlgorithm {
    private PriorityQueue<Vertex> openSet;
    private Set<Vertex> closedSet;
    private Vertex startVertex;
    private Vertex endVertex;
    private boolean pathFound = false;
    private boolean initialized = false;
    private Map<String, Double> fScoreMap; // For table visualization
    private Map<String, Double> gScoreMap; // For table visualization

    public AStarAlgorithm(Graph graph) {
        super(graph);
    }

    @Override
    public void initialize() {
        // Reset everything
        reset();
        
        startVertex = graph.getStartVertex();
        endVertex = graph.getEndVertex();
        
        if (startVertex == null || endVertex == null) {
            return;
        }
        
        // Initialize data structures
        openSet = new PriorityQueue<>(Comparator.comparingDouble(Vertex::getFScore));
        closedSet = new HashSet<>();
        fScoreMap = new HashMap<>();
        gScoreMap = new HashMap<>();
        
        // Initialize start vertex
        startVertex.setGScore(0);
        startVertex.setFScore(heuristic(startVertex, endVertex));
        startVertex.setFrontier(true);
        openSet.add(startVertex);
        
        // Initialize score maps for visualization
        for (Vertex v : graph.getVertices()) {
            gScoreMap.put(v.getId(), Double.POSITIVE_INFINITY);
            fScoreMap.put(v.getId(), Double.POSITIVE_INFINITY);
        }
        gScoreMap.put(startVertex.getId(), 0.0);
        fScoreMap.put(startVertex.getId(), heuristic(startVertex, endVertex));
        
        initialized = true;
        isRunning = true;
    }

    @Override
    public boolean step() {
        if (!initialized || !isRunning) {
            initialize();
        }
        
        if (openSet.isEmpty()) {
            isRunning = false;
            return false; // No path found
        }
        
        // Get vertex with lowest fScore
        Vertex current = openSet.poll();
        current.setFrontier(false);
        
        // Check if we reached the end
        if (current.equals(endVertex)) {
            isRunning = false;
            pathFound = true;
            reconstructPath(current);
            
            // Notify with final step
            List<Vertex> pathVertices = reconstructPath(current);
            List<Edge> pathEdges = new ArrayList<>();
            for (int i = 0; i < pathVertices.size() - 1; i++) {
                Edge edge = graph.getEdge(pathVertices.get(i), pathVertices.get(i + 1));
                if (edge != null) {
                    pathEdges.add(edge);
                }
            }
            
            notifyStepCallbacks(new AlgorithmStep(
                current,
                pathVertices,
                pathEdges,
                "Path found! Total distance: " + current.getGScore()
            ));
            
            return false; // Algorithm complete
        }
        
        // Mark as visited
        current.setVisited(true);
        closedSet.add(current);
        
        // Get all neighbors
        List<Vertex> neighbors = graph.getNeighbors(current);
        List<Vertex> updatedVertices = new ArrayList<>();
        List<Edge> updatedEdges = new ArrayList<>();
        updatedVertices.add(current);
        
        StringBuilder stepDescription = new StringBuilder("Examining vertex " + current.getId() + " (f=" + current.getFScore() + ", g=" + current.getGScore() + ", h=" + (current.getFScore() - current.getGScore()) + ")");
        
        for (Vertex neighbor : neighbors) {
            if (closedSet.contains(neighbor)) {
                continue; // Already evaluated
            }
            
            // Get the edge between current and neighbor
            Edge edge = graph.getEdge(current, neighbor);
            updatedEdges.add(edge);
            
            // Calculate new gScore (cost from start to neighbor through current)
            double tentativeGScore = current.getGScore() + edge.getWeight();
            
            // If this path is better than any previous one
            if (tentativeGScore < neighbor.getGScore()) {
                // Update neighbor
                neighbor.setParent(current);
                neighbor.setGScore(tentativeGScore);
                double hScore = heuristic(neighbor, endVertex);
                neighbor.setFScore(tentativeGScore + hScore);
                
                gScoreMap.put(neighbor.getId(), tentativeGScore);
                fScoreMap.put(neighbor.getId(), tentativeGScore + hScore);
                
                stepDescription.append("\nFound better path to ")
                    .append(neighbor.getId())
                    .append(" (f=")
                    .append(neighbor.getFScore())
                    .append(", g=")
                    .append(tentativeGScore)
                    .append(", h=")
                    .append(hScore)
                    .append(")");
                
                if (!openSet.contains(neighbor)) {
                    neighbor.setFrontier(true);
                    openSet.add(neighbor);
                    updatedVertices.add(neighbor);
                } else {
                    // Update position in priority queue (remove and re-add)
                    openSet.remove(neighbor);
                    openSet.add(neighbor);
                    updatedVertices.add(neighbor);
                }
            } else {
                stepDescription.append("\nPath to ")
                    .append(neighbor.getId())
                    .append(" is not better (current g=")
                    .append(neighbor.getGScore())
                    .append(", new g=")
                    .append(tentativeGScore)
                    .append(")");
            }
        }
        
        // Notify callbacks of updated vertices and edges
        notifyStepCallbacks(new AlgorithmStep(
            current,
            updatedVertices,
            updatedEdges,
            stepDescription.toString()
        ));
        
        return true; // Continue algorithm
    }

    @Override
    public List<Vertex> run() {
        initialize();
        
        while (step()) {
            // Continue stepping until done
        }
        
        if (pathFound) {
            return reconstructPath(endVertex);
        } else {
            return Collections.emptyList();
        }
    }

    @Override
    public void reset() {
        super.reset();
        graph.resetPath();
        openSet = null;
        closedSet = null;
        fScoreMap = null;
        gScoreMap = null;
        pathFound = false;
        initialized = false;
    }
    
    /**
     * Calculate heuristic (euclidean distance) between two vertices
     */
    private double heuristic(Vertex a, Vertex b) {
        // Euclidean distance for 2D space
        return Math.sqrt(
            Math.pow(a.getX() - b.getX(), 2) + 
            Math.pow(a.getY() - b.getY(), 2)
        );
    }
    
    /**
     * Get the current f-score map for table visualization
     */
    public Map<String, Double> getFScoreMap() {
        return fScoreMap;
    }
    
    /**
     * Get the current g-score map for table visualization
     */
    public Map<String, Double> getGScoreMap() {
        return gScoreMap;
    }
} 