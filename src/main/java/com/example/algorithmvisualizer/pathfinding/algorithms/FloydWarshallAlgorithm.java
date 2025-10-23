package com.example.algorithmvisualizer.pathfinding.algorithms;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;

import java.util.*;

/**
 * Implementation of Floyd-Warshall algorithm for finding all-pairs shortest paths
 * in a weighted graph, which may include negative weight edges
 */
public class FloydWarshallAlgorithm extends PathfindingAlgorithm {
    private double[][] distances;
    private int[][] next;
    private List<Vertex> vertices;
    private Map<Vertex, Integer> vertexIndices;
    private int currentK = -1;
    private int currentI = 0;
    private int currentJ = 0;
    private boolean isInitialized = false;
    private boolean isNegativeCycle = false;
    private Vertex currentVertex;
    
    public FloydWarshallAlgorithm(Graph graph) {
        super(graph);
    }
    
    @Override
    public void initialize() {
        if (isInitialized) {
            reset();
        }
        
        // Get all vertices and create an index map
        vertices = new ArrayList<>(graph.getVertices());
        int n = vertices.size();
        
        vertexIndices = new HashMap<>();
        for (int i = 0; i < n; i++) {
            vertexIndices.put(vertices.get(i), i);
        }
        
        // Initialize distance matrix and next matrix
        distances = new double[n][n];
        next = new int[n][n];
        
        // Fill with infinity and set diagonal to 0
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    distances[i][j] = 0;
                } else {
                    distances[i][j] = Double.POSITIVE_INFINITY;
                }
                next[i][j] = -1;
            }
        }
        
        // Initialize edges
        for (Edge edge : graph.getEdges()) {
            Vertex source = edge.getSource();
            Vertex target = edge.getTarget();
            
            if (vertexIndices.containsKey(source) && vertexIndices.containsKey(target)) {
                int i = vertexIndices.get(source);
                int j = vertexIndices.get(target);
                distances[i][j] = edge.getWeight();
                next[i][j] = j;
            }
        }
        
        currentK = -1;
        currentI = 0;
        currentJ = 0;
        isInitialized = true;
    }
    
    @Override
    public boolean step() {
        if (!isInitialized || isNegativeCycle) {
            return false;
        }
        
        int n = vertices.size();
        
        // If k is -1, increment it and return
        if (currentK == -1) {
            currentK = 0;
            
            notifyStepCallbacks(new AlgorithmStep(
                null,
                new ArrayList<>(),
                new ArrayList<>(),
                "Starting Floyd-Warshall algorithm. This will find shortest paths between all pairs of vertices."
            ));
            
            return true;
        }
        
        // If we've completed all k iterations, we're done
        if (currentK >= n) {
            // Check for negative cycles (diagonal elements)
            for (int i = 0; i < n; i++) {
                if (distances[i][i] < 0) {
                    isNegativeCycle = true;
                    
                    notifyStepCallbacks(new AlgorithmStep(
                        null,
                        new ArrayList<>(),
                        new ArrayList<>(),
                        "Negative cycle detected! Some shortest paths may not be well-defined."
                    ));
                    
                    isRunning = false;
                    return false;
                }
            }
            
            // If we found the path between start and end, reconstruct it
            Vertex startVertex = graph.getStartVertex();
            Vertex endVertex = graph.getEndVertex();
            if (startVertex != null && endVertex != null) {
                Integer startIdx = vertexIndices.get(startVertex);
                Integer endIdx = vertexIndices.get(endVertex);
                
                if (startIdx != null && endIdx != null) {
                    if (distances[startIdx][endIdx] < Double.POSITIVE_INFINITY) {
                        List<Vertex> path = reconstructPath(startVertex, endVertex);
                        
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
                            endVertex,
                            updatedVertices,
                            updatedEdges,
                            "Path found from " + startVertex.getId() + " to " + endVertex.getId() + 
                            ". Total distance: " + distances[startIdx][endIdx]
                        ));
                    } else {
                        notifyStepCallbacks(new AlgorithmStep(
                            null,
                            new ArrayList<>(),
                            new ArrayList<>(),
                            "No path found from " + startVertex.getId() + " to " + endVertex.getId() + "."
                        ));
                    }
                }
            }
            
            isRunning = false;
            return false;
        }
        
        // Floyd-Warshall main algorithm step
        // Process one cell of the matrix at a time
        if (currentI < n && currentJ < n) {
            double throughK = distances[currentI][currentK] + distances[currentK][currentJ];
            
            List<Vertex> updatedVertices = new ArrayList<>();
            List<Edge> updatedEdges = new ArrayList<>();
            
            Vertex fromVertex = vertices.get(currentI);
            Vertex toVertex = vertices.get(currentJ);
            Vertex intermediateVertex = vertices.get(currentK);
            
            updatedVertices.add(fromVertex);
            updatedVertices.add(toVertex);
            updatedVertices.add(intermediateVertex);
            
            StringBuilder description = new StringBuilder();
            description.append("Considering path from ")
                      .append(fromVertex.getId()).append(" to ")
                      .append(toVertex.getId()).append(" through ")
                      .append(intermediateVertex.getId()).append(". ");
            
            if (throughK < distances[currentI][currentJ]) {
                // Update the distance and next matrix
                distances[currentI][currentJ] = throughK;
                next[currentI][currentJ] = next[currentI][currentK];
                
                description.append("Found shorter path: ")
                          .append(String.format("%.1f", throughK))
                          .append(" (was ")
                          .append(distances[currentI][currentJ] == Double.POSITIVE_INFINITY ? 
                                 "∞" : String.format("%.1f", distances[currentI][currentJ]))
                          .append(")");
                
                // Add edges for visualization
                if (next[currentI][currentK] != -1) {
                    Edge edge1 = graph.getEdge(fromVertex, intermediateVertex);
                    if (edge1 != null) {
                        updatedEdges.add(edge1);
                    }
                }
                
                if (next[currentK][currentJ] != -1) {
                    Edge edge2 = graph.getEdge(intermediateVertex, toVertex);
                    if (edge2 != null) {
                        updatedEdges.add(edge2);
                    }
                }
                
                // Mark vertices as being in the path
                fromVertex.setVisited(true);
                toVertex.setFrontier(true);
                intermediateVertex.setVisited(true);
            } else {
                description.append("No improvement: ")
                          .append(String.format("%.1f", throughK))
                          .append(" >= ")
                          .append(distances[currentI][currentJ] == Double.POSITIVE_INFINITY ? 
                                 "∞" : String.format("%.1f", distances[currentI][currentJ]));
            }
            
            // Increment indices
            currentJ++;
            if (currentJ >= n) {
                currentJ = 0;
                currentI++;
                if (currentI >= n) {
                    currentI = 0;
                    currentK++;
                    
                    notifyStepCallbacks(new AlgorithmStep(
                        null,
                        updatedVertices,
                        updatedEdges,
                        "Completed phase " + currentK + " of " + n + " phases."
                    ));
                    
                    return true;
                }
            }
            
            // Notify step callbacks
            notifyStepCallbacks(new AlgorithmStep(
                toVertex,
                updatedVertices,
                updatedEdges,
                description.toString()
            ));
            
            return true;
        }
        
        // This shouldn't happen, but just in case
        currentK++;
        currentI = 0;
        currentJ = 0;
        return true;
    }
    
    @Override
    public List<Vertex> run() {
        initialize();
        
        while (step()) {
            // Continue stepping until done
        }
        
        Vertex startVertex = graph.getStartVertex();
        Vertex endVertex = graph.getEndVertex();
        if (startVertex != null && endVertex != null) {
            Integer startIdx = vertexIndices.get(startVertex);
            Integer endIdx = vertexIndices.get(endVertex);
            
            if (startIdx != null && endIdx != null && distances[startIdx][endIdx] < Double.POSITIVE_INFINITY) {
                return reconstructPath(startVertex, endVertex);
            }
        }
        
        return Collections.emptyList();
    }
    
    /**
     * Reconstruct the shortest path from start to end using the 'next' matrix
     */
    private List<Vertex> reconstructPath(Vertex start, Vertex end) {
        List<Vertex> path = new ArrayList<>();
        Integer startIdx = vertexIndices.get(start);
        Integer endIdx = vertexIndices.get(end);
        
        if (startIdx == null || endIdx == null || next[startIdx][endIdx] == -1) {
            return path;
        }
        
        path.add(start);
        start.setPath(true);
        
        while (!startIdx.equals(endIdx)) {
            startIdx = next[startIdx][endIdx];
            Vertex current = vertices.get(startIdx);
            current.setPath(true);
            path.add(current);
            
            // Set parent for visualization
            if (path.size() > 1) {
                Vertex prev = path.get(path.size() - 2);
                current.setParent(prev);
                
                // Mark edge as being in the path
                Edge edge = graph.getEdge(prev, current);
                if (edge != null) {
                    edge.setPath(true);
                }
            }
        }
        
        return path;
    }
    
    @Override
    public void reset() {
        super.reset();
        distances = null;
        next = null;
        vertices = null;
        vertexIndices = null;
        currentK = -1;
        currentI = 0;
        currentJ = 0;
        isInitialized = false;
        isNegativeCycle = false;
        isRunning = false;
    }
    
    /**
     * Get the distance from start to end
     */
    public double getDistance(Vertex start, Vertex end) {
        if (!isInitialized || vertexIndices == null) {
            return Double.POSITIVE_INFINITY;
        }
        
        Integer startIdx = vertexIndices.get(start);
        Integer endIdx = vertexIndices.get(end);
        
        if (startIdx == null || endIdx == null) {
            return Double.POSITIVE_INFINITY;
        }
        
        return distances[startIdx][endIdx];
    }
    
    /**
     * Get the complete distance matrix
     */
    public double[][] getDistances() {
        return distances.clone();
    }
} 