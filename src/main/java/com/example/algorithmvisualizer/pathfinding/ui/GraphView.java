package com.example.algorithmvisualizer.pathfinding.ui;

import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * UI component to visualize the graph with vertices and edges
 */
public class GraphView extends Pane {
    private final Graph graph;
    private final Canvas canvas;
    private final GraphicsContext gc;
    
    private final int vertexRadius = 30;
    private final int canvasWidth = 800;
    private final int canvasHeight = 600;
    
    private Vertex selectedVertex = null;
    private boolean isDragging = false;
    private Vertex highlightedVertex = null;
    
    // Colors
    private final Color backgroundColor = Color.rgb(255, 255, 255); // White
    private final Color vertexDefaultColor = Color.rgb(134, 39, 176); // Purple
    private final Color vertexStartColor = Color.rgb(40, 167, 69); // Green
    private final Color vertexEndColor = Color.rgb(220, 53, 69); // Red
    private final Color vertexVisitedColor = Color.rgb(25, 111, 223); // Blue
    private final Color vertexFrontierColor = Color.rgb(255, 193, 7); // Amber
    private final Color vertexPathColor = Color.rgb(247, 103, 7); // Orange
    private final Color vertexSelectedColor = Color.rgb(13, 202, 240); // Light Blue
    private final Color vertexHighlightColor = Color.rgb(0, 215, 194); // Teal
    private final Color edgeDefaultColor = Color.rgb(173, 181, 189); // Gray
    private final Color edgePathColor = Color.rgb(247, 103, 7); // Orange
    private final Color textColor = Color.rgb(255, 255, 255); // White
    private final Color weightBgColor = Color.rgb(248, 249, 250, 0.9); // Light gray with transparency
    
    // Effects
    private final DropShadow vertexShadow = new DropShadow(12, Color.rgb(0, 0, 0, 0.4));
    private final Glow vertexGlow = new Glow(0.6);
    
    public GraphView(Graph graph) {
        this.graph = graph;
        
        // Configure this component
        setPrefSize(800, 600);
        setStyle("-fx-background-color: white;");
        getStyleClass().add("graph-view");
        
        // Create the canvas
        canvas = new Canvas(800, 600);
        getChildren().add(canvas);
        
        // Get graphics context
        gc = canvas.getGraphicsContext2D();
        gc.setLineCap(StrokeLineCap.ROUND);
        
        // Set up mouse handlers
        setupMouseHandlers();
        
        // Initial render
        render();
    }
    
    private void setupMouseHandlers() {
        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, this::handleMousePressed);
        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
        canvas.addEventHandler(MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, this::handleMouseMoved);
    }
    
    private void handleMousePressed(MouseEvent event) {
        double x = event.getX();
        double y = event.getY();
        
        // Find vertex under cursor
        Optional<Vertex> clickedVertex = findVertexAt(x, y);
        
        if (clickedVertex.isPresent()) {
            Vertex vertex = clickedVertex.get();
            
            if (event.getButton() == MouseButton.PRIMARY) {
                if (event.isControlDown()) {
                    // Ctrl+Click: Set start vertex
                    graph.setStartVertex(vertex.getId());
                    addPulseAnimation(vertex);
                } else if (event.isShiftDown()) {
                    // Shift+Click: Set end vertex
                    graph.setEndVertex(vertex.getId());
                    addPulseAnimation(vertex);
                } else {
                    // Regular click: Select for dragging
                    selectedVertex = vertex;
                    isDragging = true;
                }
            }
            
            render();
        }
    }
    
    private void handleMouseDragged(MouseEvent event) {
        if (isDragging && selectedVertex != null) {
            double x = event.getX();
            double y = event.getY();
            
            // Update vertex position
            selectedVertex.setPosition(x, y);
            
            render();
        }
    }
    
    private void handleMouseReleased(MouseEvent event) {
        isDragging = false;
    }
    
    private void handleMouseMoved(MouseEvent event) {
        double x = event.getX();
        double y = event.getY();
        
        // Find vertex under cursor for highlighting
        Optional<Vertex> hoveredVertex = findVertexAt(x, y);
        
        if (hoveredVertex.isPresent()) {
            Vertex vertex = hoveredVertex.get();
            if (highlightedVertex != vertex) {
                highlightedVertex = vertex;
                render(); // Re-render only when highlight changes
            }
        } else if (highlightedVertex != null) {
            highlightedVertex = null;
            render();
        }
    }
    
    private Optional<Vertex> findVertexAt(double x, double y) {
        Collection<Vertex> vertices = graph.getVertices();
        
        for (Vertex vertex : vertices) {
            double distance = Math.sqrt(
                Math.pow(vertex.getX() - x, 2) + 
                Math.pow(vertex.getY() - y, 2)
            );
            
            if (distance <= vertexRadius) {
                return Optional.of(vertex);
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Render the graph with all vertices and edges
     */
    public void render() {
        gc.setFill(backgroundColor);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Draw edges first (so they're behind vertices)
        for (Edge edge : graph.getEdges()) {
            drawEdge(edge);
        }
        
        // Draw vertices
        for (Vertex vertex : graph.getVertices()) {
            drawVertex(vertex);
        }
    }
    
    /**
     * Draw a single vertex
     */
    private void drawVertex(Vertex vertex) {
        double x = vertex.getX();
        double y = vertex.getY();
        
        // Choose color based on vertex state
        Color fillColor;
        if (vertex.isStart()) {
            fillColor = vertexStartColor;
        } else if (vertex.isEnd()) {
            fillColor = vertexEndColor;
        } else if (vertex.isPath()) {
            fillColor = vertexPathColor;
        } else if (vertex.isFrontier()) {
            fillColor = vertexFrontierColor;
        } else if (vertex.isVisited()) {
            fillColor = vertexVisitedColor;
        } else {
            fillColor = vertexDefaultColor;
        }
        
        // Create gradient for 3D effect
        Stop[] stops = new Stop[] {
            new Stop(0, fillColor.brighter().brighter()),
            new Stop(0.3, fillColor),
            new Stop(1, fillColor.darker().darker())
        };
        LinearGradient gradient = new LinearGradient(
            x - vertexRadius, y - vertexRadius, 
            x + vertexRadius, y + vertexRadius, 
            false, CycleMethod.NO_CYCLE, stops
        );
        
        // Apply shadow effect
        gc.save();
        
        // Draw shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.4));
        gc.fillOval(x - vertexRadius + 4, y - vertexRadius + 4, 2 * vertexRadius, 2 * vertexRadius);
        
        // Draw circle with gradient
        gc.setFill(gradient);
        gc.fillOval(x - vertexRadius, y - vertexRadius, 2 * vertexRadius, 2 * vertexRadius);
        
        // Add inner highlight for 3D effect
        gc.setFill(new Color(1, 1, 1, 0.3));
        gc.fillArc(x - vertexRadius + 3, y - vertexRadius + 3, 2 * vertexRadius - 6, 2 * vertexRadius - 6, 
                  45, 180, javafx.scene.shape.ArcType.ROUND);
        
        // Draw border (highlight if selected or hovered)
        if (vertex == selectedVertex) {
            gc.setStroke(vertexSelectedColor);
            gc.setLineWidth(4);
        } else if (vertex == highlightedVertex) {
            gc.setStroke(vertexHighlightColor);
            gc.setLineWidth(3);
        } else {
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2);
        }
        gc.strokeOval(x - vertexRadius, y - vertexRadius, 2 * vertexRadius, 2 * vertexRadius);
        
        // Draw vertex ID
        gc.setFill(textColor);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(vertex.getId(), x, y + 6);
        
        gc.restore();
    }
    
    /**
     * Draw a single edge
     */
    private void drawEdge(Edge edge) {
        Vertex source = edge.getSource();
        Vertex target = edge.getTarget();
        
        double x1 = source.getX();
        double y1 = source.getY();
        double x2 = target.getX();
        double y2 = target.getY();
        
        // Direction vector
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.sqrt(dx * dx + dy * dy);
        
        // Normalize
        if (length > 0) {
            dx /= length;
            dy /= length;
        }
        
        // Adjust start and end points to be on the vertex borders
        double startX = x1 + dx * vertexRadius;
        double startY = y1 + dy * vertexRadius;
        double endX = x2 - dx * vertexRadius;
        double endY = y2 - dy * vertexRadius;
        
        // Set edge color and width
        if (edge.isPath()) {
            // Path edge with animation effect
            gc.setStroke(edgePathColor);
            gc.setLineWidth(6);
            
            // Draw glow effect for path edges
            gc.setEffect(new Glow(0.7));
        } else {
            gc.setStroke(edgeDefaultColor);
            gc.setLineWidth(3);
            gc.setEffect(null);
        }
        
        // Draw the line
        gc.strokeLine(startX, startY, endX, endY);
        gc.setEffect(null);
        
        // Draw weight in the middle of the edge with nicer styling
        double midX = (startX + endX) / 2;
        double midY = (startY + endY) / 2;
        
        // Background circle for weight
        gc.setFill(weightBgColor);
        gc.fillOval(midX - 16, midY - 16, 32, 32);
        
        // Weight text
        gc.setStroke(Color.gray(0.8));
        gc.setLineWidth(1);
        gc.strokeOval(midX - 16, midY - 16, 32, 32);
        
        gc.setFill(Color.rgb(33, 37, 41));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.fillText(String.format("%.1f", edge.getWeight()), midX, midY + 5);
    }
    
    /**
     * Add a pulse animation to a vertex (for start/end selection)
     */
    private void addPulseAnimation(Vertex vertex) {
        double x = vertex.getX() - vertexRadius;
        double y = vertex.getY() - vertexRadius;
        double size = vertexRadius * 2;
        
        javafx.scene.shape.Circle pulseCircle = new javafx.scene.shape.Circle(
            vertex.getX(), vertex.getY(), vertexRadius
        );
        pulseCircle.setFill(Color.TRANSPARENT);
        pulseCircle.setStroke(vertex.isStart() ? vertexStartColor : vertexEndColor);
        pulseCircle.setStrokeWidth(4);
        pulseCircle.setOpacity(0.8);
        
        getChildren().add(pulseCircle);
        
        // Scale animation
        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(1.2), pulseCircle);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.8);
        scaleTransition.setToY(1.8);
        
        // Fade animation
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.2), pulseCircle);
        fadeTransition.setFromValue(0.8);
        fadeTransition.setToValue(0.0);
        
        // Play animations
        scaleTransition.play();
        fadeTransition.play();
        
        // Remove when done
        fadeTransition.setOnFinished(e -> getChildren().remove(pulseCircle));
    }
    
    /**
     * Update visualization with algorithm step
     */
    public void update(List<Vertex> vertices, List<Edge> edges) {
        // First render everything
        render();
        
        // Then highlight the updated elements
        if (edges != null) {
            for (Edge edge : edges) {
                drawEdge(edge);
            }
        }
        
        if (vertices != null) {
            for (Vertex vertex : vertices) {
                drawVertex(vertex);
                
                // Add animation for current vertex if it's not the start or end
                if (vertices.size() > 0 && vertex.equals(vertices.get(0)) 
                        && !vertex.isStart() && !vertex.isEnd() && !vertex.isPath()) {
                    addExpandEffect(vertex);
                }
            }
        }
    }
    
    /**
     * Add expansion effect for the current processed vertex
     */
    private void addExpandEffect(Vertex vertex) {
        javafx.scene.shape.Circle expandCircle = new javafx.scene.shape.Circle(
            vertex.getX(), vertex.getY(), vertexRadius - 5
        );
        
        // Set color based on vertex state
        Color color;
        if (vertex.isFrontier()) {
            color = vertexFrontierColor;
        } else if (vertex.isVisited()) {
            color = vertexVisitedColor;
        } else {
            color = vertexDefaultColor;
        }
        
        expandCircle.setFill(Color.TRANSPARENT);
        expandCircle.setStroke(color);
        expandCircle.setStrokeWidth(4);
        expandCircle.setOpacity(0.7);
        
        getChildren().add(expandCircle);
        
        // Scale animation
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(800), expandCircle);
        scaleTransition.setFromX(0.5);
        scaleTransition.setFromY(0.5);
        scaleTransition.setToX(1.5);
        scaleTransition.setToY(1.5);
        
        // Fade animation
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(800), expandCircle);
        fadeTransition.setFromValue(0.7);
        fadeTransition.setToValue(0.0);
        
        // Play animations
        scaleTransition.play();
        fadeTransition.play();
        
        // Remove when done
        fadeTransition.setOnFinished(e -> getChildren().remove(expandCircle));
    }
    
    /**
     * Reset the canvas size
     */
    public void resetSize(double width, double height) {
        canvas.setWidth(width);
        canvas.setHeight(height);
        render();
    }
} 