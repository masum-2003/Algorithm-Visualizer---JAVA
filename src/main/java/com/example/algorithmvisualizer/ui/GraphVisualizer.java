package com.example.algorithmvisualizer.ui;

import com.example.algorithmvisualizer.core.GraphModel;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Component for visualizing graph-based algorithms.
 */
public class GraphVisualizer extends Pane {
    private final Canvas canvas;
    private GraphModel model;
    
    // Dragging state
    private GraphModel.Vertex draggingVertex = null;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;
    
    // Colors
    private static final Color BACKGROUND_COLOR = Color.web("#282a36");
    private static final Color VERTEX_COLOR = Color.web("#6272a4");
    private static final Color VERTEX_BORDER_COLOR = Color.web("#8be9fd");
    private static final Color VERTEX_TEXT_COLOR = Color.web("#f8f8f2");
    private static final Color EDGE_COLOR = Color.web("#44475a");
    private static final Color EDGE_TEXT_COLOR = Color.web("#f8f8f2");
    private static final Color START_COLOR = Color.web("#50fa7b");
    private static final Color END_COLOR = Color.web("#ff5555");
    private static final Color VISITED_COLOR = Color.web("#bd93f9");
    private static final Color PATH_COLOR = Color.web("#ffb86c");
    private static final Color HIGHLIGHT_COLOR = Color.web("#f1fa8c");
    private static final Color FRONTIER_COLOR = Color.web("#8be9fd");
    
    // Adjust vertex size based on the number of vertices
    private int getVertexRadius() {
        if (model == null || model.getVertices().size() <= 0) return 20;
        
        int vertexCount = model.getVertices().size();
        // Never go below 12px even for dense graphs to ensure visibility
        if (vertexCount <= 8) return 28;
        else if (vertexCount <= 15) return 24;
        else if (vertexCount <= 25) return 20;
        else if (vertexCount <= 35) return 16;
        else return 12; // Minimum size for very dense graphs
    }
    
    private static final int EDGE_TEXT_OFFSET = 8;
    
    public GraphVisualizer() {
        canvas = new Canvas(800, 600);
        getChildren().add(canvas);
        
        // Bind canvas size to pane size
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        
        // Redraw when size changes
        widthProperty().addListener(e -> draw());
        heightProperty().addListener(e -> draw());
        
        // Setup mouse handlers for vertex dragging
        setupMouseHandlers();
    }
    
    /**
     * Sets up mouse handlers for vertex dragging.
     */
    private void setupMouseHandlers() {
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseReleased(this::handleMouseReleased);
    }
    
    /**
     * Handles mouse press events for vertex dragging.
     */
    private void handleMousePressed(MouseEvent event) {
        if (model == null) return;
        
        double x = event.getX();
        double y = event.getY();
        
        int vertexId = getVertexAt(x, y);
        if (vertexId >= 0) {
            // Found a vertex to drag
            GraphModel.Vertex vertex = model.getVertex(vertexId);
            if (vertex != null) {
                draggingVertex = vertex;
                
                // Calculate offset so the vertex doesn't jump to the mouse position
                double vertexX = vertex.x * canvas.getWidth();
                double vertexY = vertex.y * canvas.getHeight();
                
                dragOffsetX = x - vertexX;
                dragOffsetY = y - vertexY;
            }
        }
    }
    
    /**
     * Handles mouse drag events for vertex movement.
     */
    private void handleMouseDragged(MouseEvent event) {
        if (draggingVertex == null || model == null) return;
        
        // Calculate new position
        double newX = (event.getX() - dragOffsetX) / canvas.getWidth();
        double newY = (event.getY() - dragOffsetY) / canvas.getHeight();
        
        // Ensure position is within bounds
        newX = Math.max(0.05, Math.min(0.95, newX));
        newY = Math.max(0.05, Math.min(0.95, newY));
        
        // Create a new vertex with updated position
        GraphModel.Vertex updatedVertex = new GraphModel.Vertex(
            draggingVertex.id, 
            newX, 
            newY
        );
        
        // Copy state and other properties
        updatedVertex.state = draggingVertex.state;
        updatedVertex.distance = draggingVertex.distance;
        updatedVertex.previous = draggingVertex.previous;
        
        // Remove old vertex and add updated one
        model.updateVertexPosition(draggingVertex, updatedVertex);
        
        // Update reference
        draggingVertex = updatedVertex;
        
        // Redraw the graph
        draw();
    }
    
    /**
     * Handles mouse release events for vertex dragging.
     */
    private void handleMouseReleased(MouseEvent event) {
        draggingVertex = null;
    }
    
    /**
     * Sets the data model to visualize.
     */
    public void setModel(GraphModel model) {
        this.model = model;
        draw();
    }
    
    /**
     * Updates the visualization with the current model state.
     */
    public void update() {
        if (model != null) {
            draw();
        }
    }
    
    /**
     * Gets the coordinates of the vertex nearest to the given point.
     * Returns the vertex ID or -1 if no vertex is near.
     */
    public int getVertexAt(double x, double y) {
        if (model == null) return -1;
        
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        int radius = getVertexRadius();
        
        for (GraphModel.Vertex vertex : model.getVertices()) {
            double vx = vertex.x * width;
            double vy = vertex.y * height;
            
            double distance = Math.sqrt(Math.pow(x - vx, 2) + Math.pow(y - vy, 2));
            if (distance <= radius * 1.2) {
                return vertex.id;
            }
        }
        
        return -1;
    }
    
    /**
     * Draws the current graph state on the canvas.
     */
    private void draw() {
        if (model == null) return;
        
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        
        // Clear the canvas
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, width, height);
        
        // Draw background grid
        drawGrid(gc, width, height);
        
        // First pass: Draw edges 
        drawEdges(gc, width, height);
        
        // Second pass: Draw vertices on top
        drawVertices(gc, width, height);
        
        // Third pass: Draw vertex IDs/labels
        drawVertexLabels(gc, width, height);
    }
    
    /**
     * Draws a grid background.
     */
    private void drawGrid(GraphicsContext gc, double width, double height) {
        gc.setStroke(Color.web("#44475a", 0.2));
        gc.setLineWidth(0.5);
        
        // Draw grid lines
        double gridSpacing = 40;
        
        // Vertical lines
        for (double x = gridSpacing; x < width; x += gridSpacing) {
            gc.strokeLine(x, 0, x, height);
        }
        
        // Horizontal lines
        for (double y = gridSpacing; y < height; y += gridSpacing) {
            gc.strokeLine(0, y, width, y);
        }
    }
    
    /**
     * Draws all vertices.
     */
    private void drawVertices(GraphicsContext gc, double width, double height) {
        int radius = getVertexRadius();
        
        for (GraphModel.Vertex vertex : model.getVertices()) {
            double x = vertex.x * width;
            double y = vertex.y * height;
            
            // Determine color based on state
            Color fillColor;
            switch (vertex.state) {
                case GraphModel.START:
                    fillColor = START_COLOR;
                    break;
                case GraphModel.END:
                    fillColor = END_COLOR;
                    break;
                case GraphModel.VISITED:
                    fillColor = VISITED_COLOR;
                    break;
                case GraphModel.PATH:
                    fillColor = PATH_COLOR;
                    break;
                default:
                    fillColor = VERTEX_COLOR;
            }
            
            // Draw shadow effect
            gc.setFill(Color.web("#000000", 0.4));
            gc.fillOval(x - radius + 3, y - radius + 3, radius * 2, radius * 2);
            
            // Draw vertex circle with gradient effect
            LinearGradient gradient = new LinearGradient(
                x - radius, y - radius,
                x + radius, y + radius,
                false, CycleMethod.NO_CYCLE,
                new Stop(0, fillColor),
                new Stop(1, fillColor.darker())
            );
            gc.setFill(gradient);
            gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
            
            // Add glow/highlight effect for visited or path vertices
            if (vertex.state == GraphModel.VISITED || vertex.state == GraphModel.PATH) {
                gc.setStroke(HIGHLIGHT_COLOR);
                gc.setLineWidth(2.5);
                gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
            } else {
                // Normal border
                gc.setStroke(VERTEX_BORDER_COLOR);
                gc.setLineWidth(1.5);
                gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
            }
        }
    }
    
    /**
     * Draws vertex labels.
     */
    private void drawVertexLabels(GraphicsContext gc, double width, double height) {
        int radius = getVertexRadius();
        int vertexCount = model.getVertices().size();
        
        // Adjust font size based on vertex count
        int fontSize = 12;
        if (vertexCount > 25) {
            fontSize = 10;
        }
        if (vertexCount > 35) {
            fontSize = 9;
        }
        
        for (GraphModel.Vertex vertex : model.getVertices()) {
            double x = vertex.x * width;
            double y = vertex.y * height;
            
            // Draw vertex ID or letter label (A, B, C...)
            gc.setFill(VERTEX_TEXT_COLOR);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, fontSize));
            gc.setTextAlign(TextAlignment.CENTER);
            
            // Use letters for smaller graphs, numbers for larger ones
            String label;
            if (vertex.id < 26 && vertexCount <= 26) {
                label = String.valueOf((char)('A' + vertex.id));
            } else {
                label = String.valueOf(vertex.id);
            }
            gc.fillText(label, x, y + fontSize/3);
            
            // Draw distance if it's finite (for Dijkstra)
            if (vertex.distance != Double.POSITIVE_INFINITY && 
                vertex.state != GraphModel.START && 
                vertex.state != GraphModel.END) {
                String distText = String.format("%.1f", vertex.distance);
                gc.setFont(Font.font("Arial", Math.max(8, fontSize-2)));
                gc.setFill(Color.WHITE);
                gc.fillText(distText, x, y - radius - 3);
            }
        }
    }
    
    /**
     * Draws all edges.
     */
    private void drawEdges(GraphicsContext gc, double width, double height) {
        int radius = getVertexRadius();
        
        // First: Draw regular edges
        for (GraphModel.Edge edge : model.getEdges()) {
            if (!edge.isPath) {
                drawEdge(gc, edge, width, height, radius);
            }
        }
        
        // Second: Draw path edges on top
        for (GraphModel.Edge edge : model.getEdges()) {
            if (edge.isPath) {
                drawEdge(gc, edge, width, height, radius);
            }
        }
    }
    
    /**
     * Draws an edge.
     */
    private void drawEdge(GraphicsContext gc, GraphModel.Edge edge, double width, double height, int radius) {
        double x1 = edge.source.x * width;
        double y1 = edge.source.y * height;
        double x2 = edge.target.x * width;
        double y2 = edge.target.y * height;
        
        // Calculate the distance and angle between nodes
        double dx = x2 - x1;
        double dy = y2 - y1;
        double distance = Math.sqrt(dx * dx + dy * dy);
        double angle = Math.atan2(dy, dx);
        
        // Adjust start and end points to connect to vertex borders
        double startX = x1 + Math.cos(angle) * radius;
        double startY = y1 + Math.sin(angle) * radius;
        double endX = x2 - Math.cos(angle) * radius;
        double endY = y2 - Math.sin(angle) * radius;
        
        // Adjust line width based on vertex count (thinner lines for dense graphs)
        double lineWidth = 2.0;
        int vertexCount = model.getVertices().size();
        if (vertexCount > 25) {
            lineWidth = 1.5;
        }
        if (vertexCount > 35) {
            lineWidth = 1.0;
        }
        
        // Determine color based on whether edge is part of the path
        if (edge.isPath) {
            // Create gradient for path edges
            LinearGradient gradient = new LinearGradient(
                startX, startY, endX, endY, false, CycleMethod.NO_CYCLE,
                new Stop(0, PATH_COLOR),
                new Stop(1, PATH_COLOR.deriveColor(0, 1, 1, 0.7))
            );
            gc.setStroke(gradient);
            gc.setLineWidth(lineWidth * 2); // Path edges are twice as thick
        } else {
            gc.setStroke(EDGE_COLOR);
            gc.setLineWidth(lineWidth);
        }
        
        // Draw the edge
        gc.strokeLine(startX, startY, endX, endY);
        
        // Draw arrow head (smaller for dense graphs)
        double arrowSize = (edge.isPath ? 12 : 10);
        if (vertexCount > 25) arrowSize *= 0.8;
        if (vertexCount > 35) arrowSize *= 0.7;
        
        drawArrowHead(gc, endX, endY, angle, edge.isPath, arrowSize);
        
        // Draw weight text
        double midX = (startX + endX) / 2;
        double midY = (startY + endY) / 2;
        
        // Offset the text perpendicular to the line to avoid crossing the line
        double perpAngle = angle + Math.PI / 2;
        double offsetX = Math.cos(perpAngle) * EDGE_TEXT_OFFSET;
        double offsetY = Math.sin(perpAngle) * EDGE_TEXT_OFFSET;
        
        // Draw weight with contrasting background for readability
        String weightText = String.valueOf(edge.weight);
        
        // Adjust text size for dense graphs
        int fontSize = 12;
        if (vertexCount > 25) {
            fontSize = 10;
        }
        if (vertexCount > 35) {
            fontSize = 8;
        }
        
        double textWidth = weightText.length() * (fontSize * 0.6);
        double textHeight = fontSize + 4;
        
        // Draw background for text
        gc.setFill(Color.web("#282a36", 0.8));
        gc.fillRoundRect(midX + offsetX - textWidth/2 - 3, 
                         midY + offsetY - textHeight/2, 
                         textWidth + 6, textHeight, 5, 5);
        
        // Draw weight text with appropriate font size
        gc.setFill(edge.isPath ? PATH_COLOR : EDGE_TEXT_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, fontSize));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(weightText, midX + offsetX, midY + offsetY + fontSize/3);
    }
    
    /**
     * Draws an arrow head.
     */
    private void drawArrowHead(GraphicsContext gc, double x, double y, double angle, boolean isPath, double arrowSize) {
        double arrowAngle = Math.PI / 7; // Angle of arrow head
        
        double x1 = x - arrowSize * Math.cos(angle - arrowAngle);
        double y1 = y - arrowSize * Math.sin(angle - arrowAngle);
        double x2 = x - arrowSize * Math.cos(angle + arrowAngle);
        double y2 = y - arrowSize * Math.sin(angle + arrowAngle);
        
        gc.setFill(gc.getStroke()); // Use same color as the line
        
        // Draw the arrow head
        double[] xPoints = {x, x1, x2};
        double[] yPoints = {y, y1, y2};
        gc.fillPolygon(xPoints, yPoints, 3);
    }
} 