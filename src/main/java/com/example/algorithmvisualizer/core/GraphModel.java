package com.example.algorithmvisualizer.core;

import java.util.*;

/**
 * Data model for graph-based algorithms like Dijkstra's algorithm.
 */
public class GraphModel implements DataModel {
    // Node states
    public static final int NORMAL = 0;
    public static final int START = 1;
    public static final int END = 2;
    public static final int VISITED = 3;
    public static final int PATH = 4;
    
    private final List<Vertex> vertices;
    private final List<Edge> edges;
    private final Map<Integer, Vertex> vertexMap;
    
    private Vertex startVertex;
    private Vertex endVertex;
    
    /**
     * Create a new empty graph.
     */
    public GraphModel() {
        vertices = new ArrayList<>();
        edges = new ArrayList<>();
        vertexMap = new HashMap<>();
    }
    
    /**
     * Create a random graph with the specified number of vertices.
     * 
     * @param vertexCount Number of vertices to create
     * @param edgeDensity Value between 0-1 representing how many potential edges to create
     */
    public GraphModel(int vertexCount, double edgeDensity) {
        this();
        Random random = new Random();
        
        // Limit vertex count to prevent overcrowding
        vertexCount = Math.min(vertexCount, 40);
        
        // Create vertices with improved spacing using force-directed placement
        placeVerticesForceDirected(vertexCount);
        
        // Create edges using a planar-like approach to minimize crossings
        createEdgesWithReducedCrossings(edgeDensity, random);
        
        // Set start and end vertices to be reasonably distant
        if (vertexCount > 0) {
            // Start with a vertex near one side
            setStartVertex(vertices.get(0));
            
            // Find a vertex that's relatively far from the start
            Vertex farthest = null;
            double maxDist = -1;
            
            for (Vertex v : vertices) {
                if (v != startVertex) {
                    double dist = calculateDistance(startVertex, v);
                    if (dist > maxDist) {
                        maxDist = dist;
                        farthest = v;
                    }
                }
            }
            
            if (farthest != null) {
                setEndVertex(farthest);
            } else if (vertices.size() > 1) {
                setEndVertex(vertices.get(1));
            }
        }
    }
    
    /**
     * Uses force-directed placement to position vertices in a way that minimizes overlaps.
     */
    private void placeVerticesForceDirected(int vertexCount) {
        // First place vertices in a grid-like pattern - use a more conservative approach
        int gridSize = (int) Math.ceil(Math.sqrt(vertexCount));
        double cellSize = 1.0 / (gridSize + 1);
        
        // Create initial vertex positions with moderate spacing
        List<double[]> positions = new ArrayList<>();
        for (int i = 0; i < vertexCount; i++) {
            int row = i / gridSize;
            int col = i % gridSize;
            
            // Add some jitter to avoid perfect alignment
            double jitterX = (Math.random() - 0.5) * cellSize * 0.3;
            double jitterY = (Math.random() - 0.5) * cellSize * 0.3;
            
            double x = 0.1 + cellSize * col + jitterX;
            double y = 0.1 + cellSize * row + jitterY;
            
            // Ensure positions stay within bounds (use wider bounds)
            x = Math.max(0.05, Math.min(0.95, x));
            y = Math.max(0.05, Math.min(0.95, y));
            
            positions.add(new double[]{x, y});
        }
        
        // Use more conservative force parameters
        double k = 0.05;  // Base repulsion constant
        if (vertexCount <= 10) {
            k = 0.05;
        } else if (vertexCount <= 20) {
            k = 0.07;
        } else if (vertexCount <= 30) {
            k = 0.1;
        } else {
            k = 0.12;
        }
        
        int iterations = 50;  // Fewer iterations but still enough to separate
        
        for (int iter = 0; iter < iterations; iter++) {
            // For each vertex, calculate repulsive forces
            for (int i = 0; i < positions.size(); i++) {
                double[] pos1 = positions.get(i);
                double fx = 0, fy = 0;
                
                // Apply repulsive forces from all other vertices
                for (int j = 0; j < positions.size(); j++) {
                    if (i == j) continue;
                    
                    double[] pos2 = positions.get(j);
                    double dx = pos1[0] - pos2[0];
                    double dy = pos1[1] - pos2[1];
                    double dist = Math.max(0.001, Math.sqrt(dx * dx + dy * dy));
                    
                    // Stronger repulsive force for closer vertices 
                    double force = k / (dist * dist);
                    fx += force * dx / dist;
                    fy += force * dy / dist;
                }
                
                // Apply border forces to keep vertices inside
                double borderForce = 0.1;
                if (pos1[0] < 0.1) fx += borderForce;
                if (pos1[0] > 0.9) fx -= borderForce;
                if (pos1[1] < 0.1) fy += borderForce;
                if (pos1[1] > 0.9) fy -= borderForce;
                
                // Move the vertex (with damping that decreases over time)
                double damping = 0.8 * (1 - (double)iter / iterations * 0.5);
                pos1[0] += fx * damping;
                pos1[1] += fy * damping;
                
                // Ensure vertices stay within bounds
                pos1[0] = Math.max(0.05, Math.min(0.95, pos1[0]));
                pos1[1] = Math.max(0.05, Math.min(0.95, pos1[1]));
            }
        }
        
        // Now create vertices with the final positions
        for (int i = 0; i < vertexCount; i++) {
            double[] pos = positions.get(i);
            Vertex vertex = new Vertex(i, pos[0], pos[1]);
            addVertex(vertex);
        }
    }
    
    /**
     * Calculate appropriate force constant based on vertex count.
     * For more vertices, we need stronger repulsion.
     */
    private double calculateForceConstant(int vertexCount) {
        // Use more conservative force constants
        double baseForce = 0.05;
        if (vertexCount <= 10) {
            return baseForce;
        } else if (vertexCount <= 20) {
            return baseForce * 1.2;
        } else if (vertexCount <= 30) {
            return baseForce * 1.5;
        } else {
            return baseForce * 1.8;
        }
    }
    
    private void createEdgesWithReducedCrossings(double edgeDensity, Random random) {
        int vertexCount = vertices.size();
        
        // First create a minimum spanning tree to ensure connectivity
        List<Edge> candidateEdges = new ArrayList<>();
        for (int i = 0; i < vertexCount; i++) {
            for (int j = i + 1; j < vertexCount; j++) {
                Vertex v1 = vertices.get(i);
                Vertex v2 = vertices.get(j);
                double weight = calculateDistance(v1, v2) * 100;
                weight = Math.round(weight * 10) / 10.0; // Round to 1 decimal place
                candidateEdges.add(new Edge(v1, v2, weight));
            }
        }
        
        // Sort by weight (distance)
        candidateEdges.sort(Comparator.comparingDouble(e -> e.weight));
        
        // Use Kruskal's algorithm to create minimum spanning tree
        Set<Vertex> connectedVertices = new HashSet<>();
        for (Edge edge : candidateEdges) {
            // If adding this edge doesn't create too many crossings, add it
            if (connectedVertices.isEmpty() || 
                (connectedVertices.contains(edge.source) && !connectedVertices.contains(edge.target)) ||
                (connectedVertices.contains(edge.target) && !connectedVertices.contains(edge.source))) {
                
                addEdge(edge);
                connectedVertices.add(edge.source);
                connectedVertices.add(edge.target);
                
                // If all vertices are connected, stop
                if (connectedVertices.size() == vertexCount) {
                    break;
                }
            }
        }
        
        // Add some additional edges with preference to shorter ones
        // but limit total edges to avoid clutter
        int maxAdditionalEdges = Math.min(vertexCount, 15);
        int addedEdges = 0;
        
        for (Edge edge : candidateEdges) {
            if (edges.stream().noneMatch(e -> 
                (e.source == edge.source && e.target == edge.target) || 
                (e.source == edge.target && e.target == edge.source))) {
                
                // Check if this edge creates too many crossings
                if (edgeCreatesFewCrossings(edge) && random.nextDouble() < edgeDensity) {
                    addEdge(edge);
                    addedEdges++;
                    
                    if (addedEdges >= maxAdditionalEdges) {
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Check if adding this edge would create too many crossings with existing edges.
     */
    private boolean edgeCreatesFewCrossings(Edge newEdge) {
        int crossings = 0;
        int maxAllowedCrossings = 2; // Limit the number of crossings allowed
        
        for (Edge edge : edges) {
            if (edge.source != newEdge.source && edge.source != newEdge.target &&
                edge.target != newEdge.source && edge.target != newEdge.target) {
                
                // Check if these two edges intersect
                if (edgesIntersect(
                    newEdge.source.x, newEdge.source.y, newEdge.target.x, newEdge.target.y,
                    edge.source.x, edge.source.y, edge.target.x, edge.target.y)) {
                    crossings++;
                    
                    if (crossings > maxAllowedCrossings) {
                        return false;
                    }
                }
            }
        }
        
        return true;
    }
    
    /**
     * Check if two line segments intersect.
     */
    private boolean edgesIntersect(double x1, double y1, double x2, double y2, 
                                  double x3, double y3, double x4, double y4) {
        // Calculate the direction vectors
        double dx1 = x2 - x1;
        double dy1 = y2 - y1;
        double dx2 = x4 - x3;
        double dy2 = y4 - y3;
        
        // Calculate the determinant
        double det = dx1 * dy2 - dy1 * dx2;
        
        // If determinant is zero, lines are parallel
        if (Math.abs(det) < 1e-8) return false;
        
        // Calculate the parameters
        double s = ((x1 - x3) * dy2 - (y1 - y3) * dx2) / det;
        double t = ((x3 - x1) * dy1 - (y3 - y1) * dx1) / -det;
        
        // Check if the intersection point is within both line segments
        return s >= 0 && s <= 1 && t >= 0 && t <= 1;
    }
    
    /**
     * Calculate Euclidean distance between two vertices.
     */
    private double calculateDistance(Vertex v1, Vertex v2) {
        return Math.sqrt(Math.pow(v1.x - v2.x, 2) + Math.pow(v1.y - v2.y, 2));
    }
    
    /**
     * Adds a vertex to the graph.
     */
    public void addVertex(Vertex vertex) {
        vertices.add(vertex);
        vertexMap.put(vertex.id, vertex);
    }
    
    /**
     * Adds an edge to the graph.
     */
    public void addEdge(Edge edge) {
        // Check if edge already exists
        for (Edge e : edges) {
            if ((e.source == edge.source && e.target == edge.target) ||
                (e.source == edge.target && e.target == edge.source)) {
                return; // Edge already exists
            }
        }
        edges.add(edge);
    }
    
    /**
     * Sets the start vertex.
     */
    public void setStartVertex(Vertex vertex) {
        // Reset previous start if exists
        if (startVertex != null) {
            startVertex.state = NORMAL;
        }
        
        startVertex = vertex;
        if (startVertex != null) {
            startVertex.state = START;
        }
    }
    
    /**
     * Sets the end vertex.
     */
    public void setEndVertex(Vertex vertex) {
        // Reset previous end if exists
        if (endVertex != null) {
            endVertex.state = NORMAL;
        }
        
        endVertex = vertex;
        if (endVertex != null) {
            endVertex.state = END;
        }
    }
    
    /**
     * Gets the start vertex.
     */
    public Vertex getStartVertex() {
        return startVertex;
    }
    
    /**
     * Gets the end vertex.
     */
    public Vertex getEndVertex() {
        return endVertex;
    }
    
    /**
     * Gets all vertices.
     */
    public List<Vertex> getVertices() {
        return vertices;
    }
    
    /**
     * Gets all edges.
     */
    public List<Edge> getEdges() {
        return edges;
    }
    
    /**
     * Gets a vertex by ID.
     */
    public Vertex getVertex(int id) {
        return vertexMap.get(id);
    }
    
    /**
     * Resets all vertices to normal state except start and end.
     */
    public void resetStates() {
        for (Vertex vertex : vertices) {
            if (vertex != startVertex && vertex != endVertex) {
                vertex.state = NORMAL;
            }
        }
    }
    
    /**
     * Updates the position of a vertex.
     * This replaces the old vertex with a new one at the updated position,
     * maintaining all edges and properties.
     * 
     * @param oldVertex The vertex to replace
     * @param newVertex The new vertex with updated position
     */
    public void updateVertexPosition(Vertex oldVertex, Vertex newVertex) {
        if (oldVertex == null || newVertex == null) {
            return;
        }
        
        // Update vertex in the list and map
        int index = vertices.indexOf(oldVertex);
        if (index >= 0) {
            vertices.set(index, newVertex);
            vertexMap.put(newVertex.id, newVertex);
        }
        
        // Update edges that reference this vertex
        for (Edge edge : edges) {
            if (edge.source == oldVertex) {
                // Create a new edge with the updated source
                Edge newEdge = new Edge(newVertex, edge.target, edge.weight);
                newEdge.isPath = edge.isPath;
                
                // Replace the edge
                int edgeIndex = edges.indexOf(edge);
                if (edgeIndex >= 0) {
                    edges.set(edgeIndex, newEdge);
                }
            } else if (edge.target == oldVertex) {
                // Create a new edge with the updated target
                Edge newEdge = new Edge(edge.source, newVertex, edge.weight);
                newEdge.isPath = edge.isPath;
                
                // Replace the edge
                int edgeIndex = edges.indexOf(edge);
                if (edgeIndex >= 0) {
                    edges.set(edgeIndex, newEdge);
                }
            }
        }
        
        // Update start/end vertex references if needed
        if (startVertex == oldVertex) {
            startVertex = newVertex;
        }
        if (endVertex == oldVertex) {
            endVertex = newVertex;
        }
    }
    
    /**
     * Represents a vertex in the graph.
     */
    public static class Vertex {
        public final int id;
        public final double x; // Normalized position (0-1)
        public final double y; // Normalized position (0-1)
        public int state;
        public double distance = Double.POSITIVE_INFINITY;
        public Vertex previous = null;
        
        public Vertex(int id, double x, double y) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.state = NORMAL;
        }
        
        @Override
        public String toString() {
            return "Vertex " + id;
        }
    }
    
    /**
     * Represents an edge in the graph.
     */
    public static class Edge {
        public final Vertex source;
        public final Vertex target;
        public final double weight;
        public boolean isPath = false;
        
        public Edge(Vertex source, Vertex target, double weight) {
            this.source = source;
            this.target = target;
            this.weight = weight;
        }
        
        @Override
        public String toString() {
            return source + " -> " + target + " (" + weight + ")";
        }
    }
    
    @Override
    public DataModel copy() {
        // For simplicity, we don't support deep copying of graphs in this example
        // In a real application, this would create a new graph with the same structure
        return this;
    }
} 