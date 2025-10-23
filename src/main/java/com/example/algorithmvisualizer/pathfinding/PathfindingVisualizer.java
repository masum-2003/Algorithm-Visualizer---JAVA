package com.example.algorithmvisualizer.pathfinding;

import com.example.algorithmvisualizer.pathfinding.algorithms.AStarAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.BFSAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.BellmanFordAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.DFSAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.DijkstraAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.FloydWarshallAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.GreedyBestFirstAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.PathfindingAlgorithm;
import com.example.algorithmvisualizer.pathfinding.model.Edge;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;
import com.example.algorithmvisualizer.pathfinding.ui.AlgorithmTableView;
import com.example.algorithmvisualizer.pathfinding.ui.ControlPanel;
import com.example.algorithmvisualizer.pathfinding.ui.ControlPanel.AlgorithmType;
import com.example.algorithmvisualizer.pathfinding.ui.GraphView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Main application class for the Pathfinding Visualizer.
 */
public class PathfindingVisualizer extends Application {
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 800;
    
    private Graph graph;
    private GraphView graphView;
    private AlgorithmTableView tableView;
    private ControlPanel controlPanel;
    
    private Timeline timeline;
    private boolean isRunning = false;
    private List<Vertex> currentPathVertices = new ArrayList<>();
    private List<Edge> currentPathEdges = new ArrayList<>();
    
    @Override
    public void start(Stage primaryStage) {
        // Create the graph model
        graph = createSampleGraph();
        
        // Create UI components
        graphView = new GraphView(graph);
        tableView = new AlgorithmTableView(graph);
        controlPanel = new ControlPanel(graph);
        
        // Set up events
        setupEvents();
        
        // Create layout
        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-container");
        
        // Left side: Graph view and control panel
        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(850); // Give more space to the graph container
        VBox.setVgrow(graphView, Priority.ALWAYS);
        
        // Add components to the layout
        leftPanel.getChildren().addAll(controlPanel, graphView);
        
        // Right side: Algorithm table view
        VBox rightPanel = new VBox();
        rightPanel.setPadding(new Insets(15));
        rightPanel.setPrefWidth(350); // Increased width for better table visibility
        VBox.setVgrow(tableView, Priority.ALWAYS);
        rightPanel.getChildren().add(tableView);
        
        // Add panels to root
        root.setCenter(leftPanel);
        root.setRight(rightPanel);
        
        // Create scene
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        
        // Configure stage
        primaryStage.setTitle("Pathfinding Algorithm Visualizer");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
        
        // Handle resize events
        primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> {
            double graphWidth = newVal.doubleValue() * 0.7;
            graphView.resetSize(graphWidth, graphView.getHeight());
        });
        
        primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> {
            double graphHeight = newVal.doubleValue() - 150; // Adjust for control panel
            graphView.resetSize(graphView.getWidth(), graphHeight);
        });
    }
    
    /**
     * Start the application with a specified algorithm
     * 
     * @param primaryStage the primary stage
     * @param algorithmName the name of the algorithm to use
     */
    public void start(Stage primaryStage, String algorithmName) {
        // Create the graph model
        graph = createSampleGraph();
        
        // Create UI components
        graphView = new GraphView(graph);
        tableView = new AlgorithmTableView(graph);
        controlPanel = new ControlPanel(graph);
        
        // Select the specified algorithm
        selectAlgorithm(algorithmName);
        
        // Set up events
        setupEvents();
        
        // Create layout
        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-container");
        
        // Left side: Graph view and control panel
        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(850); // Give more space to the graph container
        VBox.setVgrow(graphView, Priority.ALWAYS);
        
        // Add components to the layout
        leftPanel.getChildren().addAll(controlPanel, graphView);
        
        // Right side: Algorithm table view
        VBox rightPanel = new VBox();
        rightPanel.setPadding(new Insets(15));
        rightPanel.setPrefWidth(350); // Increased width for better table visibility
        VBox.setVgrow(tableView, Priority.ALWAYS);
        rightPanel.getChildren().add(tableView);
        
        // Add panels to root
        root.setCenter(leftPanel);
        root.setRight(rightPanel);
        
        // Create scene
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        
        // Configure stage
        primaryStage.setTitle("Pathfinding Algorithm Visualizer");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
        
        // Handle resize events
        primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> {
            double graphWidth = newVal.doubleValue() * 0.7;
            graphView.resetSize(graphWidth, graphView.getHeight());
        });
        
        primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> {
            double graphHeight = newVal.doubleValue() - 150; // Adjust for control panel
            graphView.resetSize(graphView.getWidth(), graphHeight);
        });
    }
    
    /**
     * Set up event handlers and animation for algorithm visualization
     */
    private void setupEvents() {
        // Add algorithm callbacks
        setupAlgorithmCallback();
        
        // Create timeline for animation with slower default speed for better visualization
        timeline = new Timeline(
            new KeyFrame(Duration.millis(600), e -> stepAlgorithm())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        
        // Listen to the controlPanel's algorithm changes
        controlPanel.setAlgorithmChangeListener(algorithm -> {
            if (timeline != null && timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.stop();
            }
            setupAlgorithmCallback();
        });
        
        // Listen to the Start/Pause button 
        controlPanel.setStartClickListener(isStarting -> {
            if (isStarting) {
                startAlgorithm();
            } else {
                pauseAlgorithm();
            }
        });
        
        // Listen to the Reset button
        controlPanel.setResetClickListener(this::resetAlgorithm);
        
        // Listen to Step button
        controlPanel.setStepClickListener(this::stepAlgorithm);
        
        // Listen to speed changes
        controlPanel.setSpeedChangeListener(this::updateSpeed);
        
        // Listen to graph regeneration
        controlPanel.setRegenerateListener(this::onGraphRegenerated);
        
        // Listen to back button
        controlPanel.setBackClickListener(this::onBackClicked);
    }
    
    /**
     * Set up the callback to update visualization on each algorithm step
     */
    private void setupAlgorithmCallback() {
        PathfindingAlgorithm algorithm = controlPanel.getAlgorithm();
        if (algorithm != null) {
            // Clear existing callbacks to avoid duplicates
            algorithm.addStepCallback(step -> {
                currentPathVertices = step.getUpdatedVertices();
                currentPathEdges = step.getUpdatedEdges();
                String description = step.getDescription();
                
                // Ensure UI updates happen on the JavaFX application thread
                javafx.application.Platform.runLater(() -> {
                    graphView.update(currentPathVertices, currentPathEdges);
                    tableView.update(algorithm, description);
                    
                    // If algorithm is complete, stop the animation
                    if (!algorithm.isRunning()) {
                        pauseAlgorithm();
                        controlPanel.updateButtonStates();
                    }
                });
            });
        }
    }
    
    /**
     * Handle graph regeneration
     */
    private void onGraphRegenerated() {
        // Update the graph view
        graphView.render();
        
        // Update algorithm callback
        setupAlgorithmCallback();
        
        // Update table
        tableView.update(controlPanel.getAlgorithm(), "Graph regenerated. Click Start or Step to begin.");
    }
    
    /**
     * Start the algorithm animation
     */
    private void startAlgorithm() {
        PathfindingAlgorithm algorithm = controlPanel.getAlgorithm();
        if (algorithm == null) return;
        
        // Initialize if needed
        if (!algorithm.isRunning()) {
            algorithm.initialize();
            algorithm.setRunning(true);
        }
        
        // Set animation speed
        updateSpeed(controlPanel.getSpeed());
        
        // Start animation
        timeline.play();
        isRunning = true;
    }
    
    /**
     * Pause the algorithm animation
     */
    private void pauseAlgorithm() {
        if (timeline != null) {
            timeline.pause();
        }
        isRunning = false;
    }
    
    /**
     * Reset the visualization
     */
    private void resetAlgorithm() {
        pauseAlgorithm();
        
        // Reset the graph
        graph.reset();
        
        // Update the view
        graphView.render();
        
        // Update algorithm if it exists
        PathfindingAlgorithm algorithm = controlPanel.getAlgorithm();
        if (algorithm != null) {
            algorithm.reset();
            tableView.update(algorithm, "Algorithm reset. Click Start or Step to begin.");
        }
    }
    
    /**
     * Execute a single step of the algorithm
     */
    private void stepAlgorithm() {
        PathfindingAlgorithm algorithm = controlPanel.getAlgorithm();
        if (algorithm == null) return;
        
        // If not running, initialize
        if (!algorithm.isRunning()) {
            algorithm.initialize();
            algorithm.setRunning(true);
        }
        
        // Execute one step
        algorithm.step();
    }
    
    /**
     * Update animation speed
     */
    private void updateSpeed(int speed) {
        // Convert speed slider value (1-100) to milliseconds (1000-200)
        // Slower animation for better understanding
        int durationMs = 1000 - speed * 8;
        
        if (timeline != null) {
            // Store current state
            boolean wasRunning = isRunning;
            
            // Stop current timeline
            timeline.stop();
            
            // Create new timeline with updated speed
            timeline = new Timeline(
                new KeyFrame(Duration.millis(durationMs), e -> stepAlgorithm())
            );
            timeline.setCycleCount(Animation.INDEFINITE);
            
            // Resume if it was running
            if (wasRunning) {
                timeline.play();
            }
        }
    }
    
    /**
     * Create a sample graph for visualization
     */
    private Graph createSampleGraph() {
        Graph graph = new Graph();
        
        // Create a smaller graph with 9 vertices (3x3 grid)
        int rows = 3;
        int cols = 3;
        double spacing = 150;  // Increased spacing between vertices
        double startX = 100;
        double startY = 100;
        
        // Create vertices
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                String id = String.format("%c", 'A' + row * cols + col);
                double x = startX + col * spacing;
                double y = startY + row * spacing;
                graph.addVertex(id, x, y);
            }
        }
        
        // Connect vertices with reasonable edges
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                String currentId = String.format("%c", 'A' + row * cols + col);
                
                // Connect to right neighbor
                if (col < cols - 1) {
                    String rightId = String.format("%c", 'A' + row * cols + (col + 1));
                    double weight = 1 + Math.random() * 2; // Random weight between 1-3
                    graph.addEdge(currentId, rightId, weight);
                }
                
                // Connect to bottom neighbor
                if (row < rows - 1) {
                    String bottomId = String.format("%c", 'A' + (row + 1) * cols + col);
                    double weight = 1 + Math.random() * 2;
                    graph.addEdge(currentId, bottomId, weight);
                }
                
                // Add some diagonal edges for more interesting paths (fewer diagonals)
                if (row < rows - 1 && col < cols - 1 && Math.random() < 0.5) {
                    String diagonalId = String.format("%c", 'A' + (row + 1) * cols + (col + 1));
                    double weight = 1.5 + Math.random() * 2;
                    graph.addEdge(currentId, diagonalId, weight);
                }
            }
        }
        
        // Set start and end nodes at opposite corners
        graph.setStartVertex("A");
        graph.setEndVertex(String.format("%c", 'A' + (rows - 1) * cols + (cols - 1)));
        
        return graph;
    }
    
    /**
     * Select the algorithm based on the algorithm name
     * 
     * @param algorithmName the name of the algorithm to select
     */
    private void selectAlgorithm(String algorithmName) {
        AlgorithmType type = switch (algorithmName) {
            case "Dijkstra's Algorithm" -> AlgorithmType.DIJKSTRA;
            case "A* Algorithm" -> AlgorithmType.A_STAR;
            case "Breadth-First Search" -> AlgorithmType.BFS;
            case "Depth-First Search" -> AlgorithmType.DFS;
            case "Greedy Best-First Search" -> AlgorithmType.GREEDY;
            case "Bellman-Ford Algorithm" -> AlgorithmType.BELLMAN_FORD;
            case "Floyd-Warshall Algorithm" -> AlgorithmType.FLOYD_WARSHALL;
            default -> AlgorithmType.DIJKSTRA;
        };
        
        controlPanel.selectAlgorithm(type);
    }
    
    /**
     * Handle back button click - return to selection screen
     */
    private void onBackClicked() {
        // Stop any running animation
        if (timeline != null) {
            timeline.stop();
        }
        
        // Close the current stage
        Stage currentStage = (Stage) graphView.getScene().getWindow();
        
        // Open a new selection screen
        Stage newStage = new Stage();
        newStage.setResizable(true);
        com.example.algorithmvisualizer.ui.AlgorithmSelectionScreen selectionScreen = 
            new com.example.algorithmvisualizer.ui.AlgorithmSelectionScreen(newStage);
        selectionScreen.show();
        
        // Close the current stage after showing the new one
        currentStage.close();
    }
    
    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        launch(args);
    }
} 