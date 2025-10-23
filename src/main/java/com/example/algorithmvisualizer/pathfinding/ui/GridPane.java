package com.example.algorithmvisualizer.pathfinding.ui;

import com.example.algorithmvisualizer.pathfinding.model.Grid;
import com.example.algorithmvisualizer.pathfinding.model.Node;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * UI component to render the pathfinding grid
 */
public class GridPane extends Pane {
    private final Grid grid;
    private final Canvas canvas;
    private final GraphicsContext gc;
    
    private final int cellSize = 30;
    private final int cellPadding = 2;
    
    private boolean isDrawingWalls = false;
    private boolean isErasingWalls = false;
    private boolean isSettingStart = false;
    private boolean isSettingEnd = false;
    
    // Node colors
    private final Color wallColor = Color.rgb(20, 20, 20);
    private final Color emptyColor = Color.rgb(250, 250, 250);
    private final Color startColor = Color.rgb(50, 200, 50);
    private final Color endColor = Color.rgb(200, 50, 50);
    private final Color visitedColor = Color.rgb(100, 150, 255);
    private final Color frontierColor = Color.rgb(255, 255, 100);
    private final Color pathColor = Color.rgb(255, 215, 0);
    
    public GridPane(Grid grid) {
        this.grid = grid;
        
        // Setup canvas
        int width = grid.getCols() * cellSize;
        int height = grid.getRows() * cellSize;
        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();
        
        // Add canvas to this pane
        getChildren().add(canvas);
        
        // Set background
        setBackground(new Background(new BackgroundFill(Color.rgb(220, 220, 220), CornerRadii.EMPTY, Insets.EMPTY)));
        
        // Add event handlers
        setupMouseHandlers();
        
        // Initial render
        render();
    }
    
    /**
     * Set up mouse event handlers for interacting with the grid
     */
    private void setupMouseHandlers() {
        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, this::handleMousePressed);
        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
        canvas.addEventHandler(MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
    }
    
    /**
     * Handle mouse press events
     */
    private void handleMousePressed(MouseEvent event) {
        int col = (int) (event.getX() / cellSize);
        int row = (int) (event.getY() / cellSize);
        
        // Check for valid grid position
        if (row < 0 || row >= grid.getRows() || col < 0 || col >= grid.getCols()) {
            return;
        }
        
        if (event.getButton() == MouseButton.PRIMARY) {
            // Left click for walls or setting start/end
            if (event.isControlDown()) {
                isSettingStart = true;
                grid.setStartNode(row, col);
            } else if (event.isShiftDown()) {
                isSettingEnd = true;
                grid.setEndNode(row, col);
            } else {
                Node node = grid.getNode(row, col);
                if (node != null && !node.isStart() && !node.isEnd()) {
                    isDrawingWalls = !node.isWall();
                    grid.toggleWall(row, col);
                }
            }
        } else if (event.getButton() == MouseButton.SECONDARY) {
            // Right click to erase
            Node node = grid.getNode(row, col);
            if (node != null && node.isWall()) {
                isErasingWalls = true;
                grid.toggleWall(row, col);
            }
        }
        
        render();
    }
    
    /**
     * Handle mouse drag events
     */
    private void handleMouseDragged(MouseEvent event) {
        int col = (int) (event.getX() / cellSize);
        int row = (int) (event.getY() / cellSize);
        
        // Check for valid grid position
        if (row < 0 || row >= grid.getRows() || col < 0 || col >= grid.getCols()) {
            return;
        }
        
        if (isDrawingWalls) {
            Node node = grid.getNode(row, col);
            if (node != null && !node.isWall() && !node.isStart() && !node.isEnd()) {
                grid.toggleWall(row, col);
                render();
            }
        } else if (isErasingWalls) {
            Node node = grid.getNode(row, col);
            if (node != null && node.isWall()) {
                grid.toggleWall(row, col);
                render();
            }
        } else if (isSettingStart) {
            grid.setStartNode(row, col);
            render();
        } else if (isSettingEnd) {
            grid.setEndNode(row, col);
            render();
        }
    }
    
    /**
     * Handle mouse release events
     */
    private void handleMouseReleased(MouseEvent event) {
        isDrawingWalls = false;
        isErasingWalls = false;
        isSettingStart = false;
        isSettingEnd = false;
    }
    
    /**
     * Render the grid
     */
    public void render() {
        gc.setFill(emptyColor);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Draw each cell
        for (int row = 0; row < grid.getRows(); row++) {
            for (int col = 0; col < grid.getCols(); col++) {
                drawNode(grid.getNode(row, col));
            }
        }
    }
    
    /**
     * Draw a single node on the canvas
     */
    private void drawNode(Node node) {
        int row = node.getRow();
        int col = node.getCol();
        
        double x = col * cellSize + cellPadding;
        double y = row * cellSize + cellPadding;
        double size = cellSize - 2 * cellPadding;
        
        // Choose color based on node state
        if (node.isStart()) {
            gc.setFill(startColor);
        } else if (node.isEnd()) {
            gc.setFill(endColor);
        } else if (node.isPath()) {
            gc.setFill(pathColor);
        } else if (node.isWall()) {
            gc.setFill(wallColor);
        } else if (node.isFrontier()) {
            gc.setFill(frontierColor);
        } else if (node.isVisited()) {
            gc.setFill(visitedColor);
        } else {
            gc.setFill(emptyColor);
        }
        
        // Draw the cell
        gc.fillRect(x, y, size, size);
    }
    
    /**
     * Update the visualization with the current algorithm state
     */
    public void update(List<Node> nodes) {
        if (nodes != null) {
            for (Node node : nodes) {
                drawNode(node);
            }
        } else {
            render();
        }
    }
} 