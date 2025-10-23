package com.example.algorithmvisualizer.pathfinding.algorithms;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;

import java.util.*;

/**
 * Implementation of Bellman-Ford algorithm for pathfinding
 * Unlike Dijkstra, it can handle negative edge weights
 */
public class BellmanFordAlgorithm extends PathfindingAlgorithm {
    private Map<String, Double> distanceMap;
    private Set<Edge> currentEdges;
    private int iteration;
    private int vertexCount;
    private boolean isInitialized = false;
    private boolean isNegativeCycle = false;
    private List<Edge> allEdges;
    private int currentEdgeIndex;
    private Edge currentEdge;
    private Vertex currentSource;
    private Vertex currentTarget;
    
    public BellmanFordAlgorithm(Graph graph) {
        super(graph);
    }
    
    @Override
    public void initialize() {
        if (isInitialized) {
            reset();
        }
        
        distanceMap = new HashMap<>();
        currentEdges = new HashSet<>();
        allEdges = new ArrayList<>(graph.getEdges());
        vertexCount = graph.getVertices().size();
        iteration = 1;
        currentEdgeIndex = 0;
        isNegativeCycle = false;
        
        // Initialize distances
        Vertex startVertex = graph.getStartVertex();
        if (startVertex == null) {
            return;
        }
        
        // Set all distances to infinity except the start vertex
        for (Vertex vertex : graph.getVertices()) {
            if (vertex.equals(startVertex)) {
                distanceMap.put(vertex.getId(), 0.0);
            } else {
                distanceMap.put(vertex.getId(), Double.POSITIVE_INFINITY);
            }
        }
        
        isInitialized = true;
    }
    
    @Override
    public boolean step() {
        if (!isInitialized || isNegativeCycle) {
            return false;
        }
        
        // If we've completed all iterations, check for negative cycles
        if (iteration > vertexCount) {
            // One more pass to check for negative cycles
            if (iteration == vertexCount + 1) {
                isNegativeCycle = checkNegativeCycle();
                if (isNegativeCycle) {
                    notifyStepCallbacks(new AlgorithmStep(
                        null,
                        new ArrayList<>(),
                        new ArrayList<>(),
                        "Negative cycle detected! Bellman-Ford cannot find shortest paths."
                    ));
                    isRunning = false;
                    return false;
                }
                
                // If we found the end vertex, reconstruct the path
                Vertex endVertex = graph.getEndVertex();
                if (endVertex != null && distanceMap.get(endVertex.getId()) < Double.POSITIVE_INFINITY) {
                    List<Vertex> path = constructPath();
                    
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
                        "Path found! Total distance: " + distanceMap.get(endVertex.getId())
                    ));
                } else {
                    notifyStepCallbacks(new AlgorithmStep(
                        null,
                        new ArrayList<>(),
                        new ArrayList<>(),
                        "No path found to end vertex."
                    ));
                }
                
                isRunning = false;
                return false;
            }
            
            return false;
        }
        
        // Process one edge at a time
        if (currentEdgeIndex >= allEdges.size()) {
            // End of this iteration, move to next
            iteration++;
            currentEdgeIndex = 0;
            
            // Clear current edges highlighting
            currentEdges.clear();
            
            notifyStepCallbacks(new AlgorithmStep(
                null,
                new ArrayList<>(),
                new ArrayList<>(),
                "Completed iteration " + (iteration - 1) + " of " + vertexCount + "."
            ));
            
            return true;
        }
        
        // Get current edge to process
        currentEdge = allEdges.get(currentEdgeIndex);
        currentSource = currentEdge.getSource();
        currentTarget = currentEdge.getTarget();
        
        // Prepare for visualization
        List<Vertex> updatedVertices = new ArrayList<>();
        List<Edge> updatedEdges = new ArrayList<>();
        
        StringBuilder description = new StringBuilder();
        description.append("Iteration ").append(iteration).append("/").append(vertexCount)
                  .append(": Examining edge ").append(currentSource.getId())
                  .append(" -> ").append(currentTarget.getId())
                  .append(" (weight: ").append(String.format("%.1f", currentEdge.getWeight())).append("). ");
        
        String sourceId = currentSource.getId();
        String targetId = currentTarget.getId();
        double sourceDistance = distanceMap.get(sourceId);
        double targetDistance = distanceMap.get(targetId);
        double potentialNewDistance = sourceDistance + currentEdge.getWeight();
        
        // Update distance if we found a shorter path
        if (sourceDistance != Double.POSITIVE_INFINITY && potentialNewDistance < targetDistance) {
            distanceMap.put(targetId, potentialNewDistance);
            currentTarget.setParent(currentSource);
            
            description.append("Found shorter path to ").append(targetId)
                      .append(": ").append(String.format("%.1f", potentialNewDistance))
                      .append(" (was ").append(targetDistance == Double.POSITIVE_INFINITY ? "∞" : String.format("%.1f", targetDistance))
                      .append(")");
            
            // Mark updated vertices and edges
            currentSource.setVisited(true);
            currentTarget.setFrontier(true);
            updatedVertices.add(currentSource);
            updatedVertices.add(currentTarget);
            
            // Remember this edge for visualization
            currentEdges.add(currentEdge);
            updatedEdges.add(currentEdge);
        } else {
            if (sourceDistance == Double.POSITIVE_INFINITY) {
                description.append("Source vertex ").append(sourceId).append(" is not reachable yet.");
            } else {
                description.append("No improvement: new distance (")
                          .append(String.format("%.1f", potentialNewDistance)).append(") >= current (")
                          .append(targetDistance == Double.POSITIVE_INFINITY ? "∞" : String.format("%.1f", targetDistance))
                          .append(")");
            }
            
            // Still add vertices for visualization
            updatedVertices.add(currentSource);
            updatedVertices.add(currentTarget);
            updatedEdges.add(currentEdge);
        }
        
        // Move to next edge
        currentEdgeIndex++;
        
        // Notify step callbacks
        notifyStepCallbacks(new AlgorithmStep(
            currentTarget,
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
        
        if (isNegativeCycle) {
            return Collections.emptyList();
        }
        
        Vertex endVertex = graph.getEndVertex();
        if (endVertex != null && distanceMap.get(endVertex.getId()) < Double.POSITIVE_INFINITY) {
            return constructPath();
        }
        
        return Collections.emptyList();
    }
    
    private boolean checkNegativeCycle() {
        // Check for negative cycle by doing one more pass
        for (Edge edge : graph.getEdges()) {
            String sourceId = edge.getSource().getId();
            String targetId = edge.getTarget().getId();
            double sourceDistance = distanceMap.get(sourceId);
            double targetDistance = distanceMap.get(targetId);
            
            if (sourceDistance != Double.POSITIVE_INFINITY && 
                sourceDistance + edge.getWeight() < targetDistance) {
                return true;
            }
        }
        
        return false;
    }
    
    private List<Vertex> constructPath() {
        List<Vertex> path = new ArrayList<>();
        Vertex endVertex = graph.getEndVertex();
        
        if (endVertex == null) {
            return path;
        }
        
        // Set all vertices in the path
        Vertex current = endVertex;
        while (current != null) {
            path.add(0, current);
            current.setPath(true);
            
            // If this is not the start, mark the edge to parent
            if (current.getParent() != null) {
                Edge edge = graph.getEdge(current.getParent(), current);
                if (edge != null) {
                    edge.setPath(true);
                }
            }
            
            current = current.getParent();
        }
        
        return path;
    }
    
    @Override
    public void reset() {
        super.reset();
        distanceMap = new HashMap<>();
        currentEdges = new HashSet<>();
        iteration = 1;
        currentEdgeIndex = 0;
        isInitialized = false;
        isNegativeCycle = false;
        isRunning = false;
    }
    
    public Map<String, Double> getDistanceMap() {
        return new HashMap<>(distanceMap);
    }
} 