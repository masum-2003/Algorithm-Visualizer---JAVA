package com.example.algorithmvisualizer.pathfinding.ui;

import com.example.algorithmvisualizer.pathfinding.algorithms.AStarAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.BFSAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.BellmanFordAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.DFSAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.DijkstraAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.FloydWarshallAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.GreedyBestFirstAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.PathfindingAlgorithm;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.function.Consumer;

/**
 * Control panel for the pathfinding visualization
 */
public class ControlPanel extends VBox {
    private final Graph graph;
    private PathfindingAlgorithm algorithm;
    
    private ComboBox<AlgorithmType> algorithmComboBox;
    private Button startButton;
    private Button stepButton;
    private Button resetButton;
    private Button generateButton;
    private Button backButton;
    private Slider speedSlider;
    
    private Consumer<Integer> speedChangeListener;
    private Consumer<Boolean> startClickListener;
    private Runnable stepClickListener;
    private Runnable resetClickListener;
    private Runnable regenerateListener;
    private Runnable backClickListener;
    private Consumer<PathfindingAlgorithm> algorithmChangeListener;
    
    public enum AlgorithmType {
        DIJKSTRA("Dijkstra's Algorithm"),
        A_STAR("A* Algorithm"),
        BFS("Breadth-First Search"),
        DFS("Depth-First Search"),
        GREEDY("Greedy Best-First Search"),
        BELLMAN_FORD("Bellman-Ford Algorithm"),
        FLOYD_WARSHALL("Floyd-Warshall Algorithm");
        
        private final String displayName;
        
        AlgorithmType(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public ControlPanel(Graph graph) {
        this.graph = graph;
        
        setSpacing(12);
        setPadding(new Insets(10));
        setAlignment(Pos.TOP_CENTER);
        setPrefHeight(130); // Make more compact
        
        createControls();
        createAlgorithm(AlgorithmType.DIJKSTRA);
    }
    
    private void createControls() {
        // Create a more compact layout with horizontal arrangement
        HBox mainControlsBox = new HBox(15);
        mainControlsBox.setAlignment(Pos.CENTER_LEFT);
        
        // Left part - Algorithm selection and speed
        VBox leftControls = new VBox(8);
        
        // Title
        Label titleLabel = new Label("Pathfinding Visualizer");
        titleLabel.setFont(Font.font(18));
        titleLabel.setStyle("-fx-font-weight: bold;");
        
        // Algorithm selection
        HBox algorithmBox = new HBox(10);
        algorithmBox.setAlignment(Pos.CENTER_LEFT);
        Label algorithmLabel = new Label("Algorithm:");
        algorithmLabel.setPrefWidth(70);
        algorithmComboBox = new ComboBox<>();
        algorithmComboBox.getItems().addAll(AlgorithmType.values());
        algorithmComboBox.setValue(AlgorithmType.DIJKSTRA);
        algorithmComboBox.setOnAction(e -> createAlgorithm(algorithmComboBox.getValue()));
        algorithmComboBox.setPrefWidth(160);
        algorithmBox.getChildren().addAll(algorithmLabel, algorithmComboBox);
        
        // Speed control
        HBox speedBox = new HBox(10);
        speedBox.setAlignment(Pos.CENTER_LEFT);
        Label speedLabel = new Label("Speed:");
        speedLabel.setPrefWidth(70);
        speedSlider = new Slider(1, 100, 40); // Reduced default speed for better understanding
        speedSlider.setPrefWidth(160);
        speedSlider.setShowTickLabels(false);
        speedSlider.setShowTickMarks(false);
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (speedChangeListener != null) {
                speedChangeListener.accept(newVal.intValue());
            }
        });
        speedBox.getChildren().addAll(speedLabel, speedSlider);
        
        leftControls.getChildren().addAll(titleLabel, algorithmBox, speedBox);
        
        // Right part - Algorithm control buttons
        VBox rightControls = new VBox(8);
        rightControls.setAlignment(Pos.CENTER);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        startButton = new Button("Start");
        startButton.setOnAction(e -> {
            boolean isStarting = startButton.getText().equals("Start");
            if (isStarting) {
                startButton.setText("Pause");
                startAlgorithm();
                if (startClickListener != null) {
                    startClickListener.accept(true);
                }
            } else {
                startButton.setText("Start");
                if (startClickListener != null) {
                    startClickListener.accept(false);
                }
            }
        });
        startButton.setPrefWidth(80);
        
        stepButton = new Button("Step");
        stepButton.setOnAction(e -> {
            stepAlgorithm();
            if (stepClickListener != null) {
                stepClickListener.run();
            }
        });
        stepButton.setPrefWidth(80);
        
        resetButton = new Button("Reset");
        resetButton.setOnAction(e -> {
            resetAlgorithm();
            startButton.setText("Start");
            if (resetClickListener != null) {
                resetClickListener.run();
            }
        });
        resetButton.setPrefWidth(80);
        resetButton.getStyleClass().add("reset-button");
        
        buttonBox.getChildren().addAll(startButton, stepButton, resetButton);
        
        // Graph generation button  
        generateButton = new Button("Generate New Graph");
        generateButton.setOnAction(e -> {
            regenerateGraph();
            if (regenerateListener != null) {
                regenerateListener.run();
            }
        });
        generateButton.setPrefWidth(170);
        
        // Back button
        backButton = new Button("\u2190 Back to Selection");
        backButton.setOnAction(e -> {
            if (backClickListener != null) {
                backClickListener.run();
            }
        });
        backButton.setPrefWidth(170);
        backButton.getStyleClass().add("back-button");
        
        // Add both buttons to a VBox
        VBox buttonsBox = new VBox(8);
        buttonsBox.setAlignment(Pos.CENTER);
        buttonsBox.getChildren().addAll(generateButton, backButton);
        
        rightControls.getChildren().addAll(buttonBox, buttonsBox);
        
        mainControlsBox.getChildren().addAll(leftControls, rightControls);
        getChildren().add(mainControlsBox);
        
        // Add a tooltip with instructions
        Tooltip instructionsTooltip = new Tooltip(
            "• Drag nodes to reposition\n" +
            "• Ctrl+Click to set start node\n" +
            "• Shift+Click to set end node\n" +
            "• Watch the table for algorithm details"
        );
        instructionsTooltip.setStyle("-fx-font-size: 12;");
        
        Button helpButton = new Button("?");
        helpButton.getStyleClass().add("info-button");
        helpButton.setTooltip(instructionsTooltip);
        helpButton.setAlignment(Pos.TOP_RIGHT);
        
        HBox helpBox = new HBox(helpButton);
        helpBox.setAlignment(Pos.TOP_RIGHT);
        
        mainControlsBox.getChildren().add(helpBox);
        HBox.setHgrow(helpBox, Priority.ALWAYS);
    }
    
    private void createAlgorithm(AlgorithmType type) {
        if (algorithm != null) {
            algorithm.reset();
        }
        
        algorithm = switch (type) {
            case DIJKSTRA -> new DijkstraAlgorithm(graph);
            case A_STAR -> new AStarAlgorithm(graph);
            case BFS -> new BFSAlgorithm(graph);
            case DFS -> new DFSAlgorithm(graph);
            case GREEDY -> new GreedyBestFirstAlgorithm(graph);
            case BELLMAN_FORD -> new BellmanFordAlgorithm(graph);
            case FLOYD_WARSHALL -> new FloydWarshallAlgorithm(graph);
        };
        
        algorithm.initialize();
        
        updateButtonStates();
        
        if (algorithmChangeListener != null) {
            algorithmChangeListener.accept(algorithm);
        }
    }
    
    private void startAlgorithm() {
        if (algorithm == null || algorithm.isRunning()) {
            return;
        }
        
        // Run the algorithm
        algorithm.initialize();
        algorithm.setRunning(true);
        
        updateButtonStates();
    }
    
    private void stepAlgorithm() {
        if (algorithm == null) {
            return;
        }
        
        if (!algorithm.isRunning()) {
            algorithm.initialize();
            algorithm.setRunning(true);
        }
        
        boolean shouldContinue = algorithm.step();
        
        if (!shouldContinue) {
            algorithm.setRunning(false);
            startButton.setText("Start");
            updateButtonStates();
        }
    }
    
    private void resetAlgorithm() {
        if (algorithm != null) {
            algorithm.reset();
            algorithm.setRunning(false);
            updateButtonStates();
        }
    }
    
    private void regenerateGraph() {
        // Clear the existing graph
        while (graph.getVertices().size() > 0) {
            graph.removeVertex(graph.getVertices().iterator().next().getId());
        }
        
        // Generate random number of vertices between 6 and 10
        int numVertices = 6 + (int)(Math.random() * 5); // Random between 6-10
        
        // Choose layout type randomly
        int layoutType = (int)(Math.random() * 3); // 0 = grid, 1 = circle, 2 = random
        
        switch (layoutType) {
            case 0 -> createGridLayout(numVertices);
            case 1 -> createCircleLayout(numVertices);
            case 2 -> createRandomLayout(numVertices);
        }
        
        // Reset algorithm
        resetAlgorithm();
        createAlgorithm(algorithmComboBox.getValue());
    }
    
    /**
     * Create a grid layout with the specified number of vertices
     */
    private void createGridLayout(int numVertices) {
        // Determine grid dimensions
        int rows = (int)Math.sqrt(numVertices);
        int cols = (numVertices + rows - 1) / rows; // Ceiling division
        
        double spacing = 150;
        double startX = 100;
        double startY = 100;
        
        // Create vertices
        int vertexCount = 0;
        for (int row = 0; row < rows && vertexCount < numVertices; row++) {
            for (int col = 0; col < cols && vertexCount < numVertices; col++) {
                String id = String.format("%c", 'A' + vertexCount);
                double x = startX + col * spacing;
                double y = startY + row * spacing;
                graph.addVertex(id, x, y);
                vertexCount++;
            }
        }
        
        // Connect vertices
        for (vertexCount = 0; vertexCount < numVertices; vertexCount++) {
            String currentId = String.format("%c", 'A' + vertexCount);
            int row = vertexCount / cols;
            int col = vertexCount % cols;
            
            // Connect to right neighbor
            if (col < cols - 1 && vertexCount + 1 < numVertices) {
                String rightId = String.format("%c", 'A' + (vertexCount + 1));
                double weight = 1 + Math.random() * 2;
                graph.addEdge(currentId, rightId, weight);
            }
            
            // Connect to bottom neighbor
            if (row < rows - 1 && vertexCount + cols < numVertices) {
                String bottomId = String.format("%c", 'A' + (vertexCount + cols));
                double weight = 1 + Math.random() * 2;
                graph.addEdge(currentId, bottomId, weight);
            }
            
            // Add some diagonal edges
            if (row < rows - 1 && col < cols - 1 && vertexCount + cols + 1 < numVertices && Math.random() < 0.5) {
                String diagonalId = String.format("%c", 'A' + (vertexCount + cols + 1));
                double weight = 1.5 + Math.random() * 2;
                graph.addEdge(currentId, diagonalId, weight);
            }
        }
        
        // Set start and end vertices
        graph.setStartVertex("A");
        graph.setEndVertex(String.format("%c", 'A' + (numVertices - 1)));
    }
    
    /**
     * Create a circular layout with the specified number of vertices
     */
    private void createCircleLayout(int numVertices) {
        double centerX = 350;
        double centerY = 250;
        double radius = 200;
        
        // Create vertices in a circle
        for (int i = 0; i < numVertices; i++) {
            String id = String.format("%c", 'A' + i);
            double angle = 2 * Math.PI * i / numVertices;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            graph.addVertex(id, x, y);
        }
        
        // Connect adjacent vertices
        for (int i = 0; i < numVertices; i++) {
            String currentId = String.format("%c", 'A' + i);
            
            // Connect to next vertex
            String nextId = String.format("%c", 'A' + ((i + 1) % numVertices));
            double weight = 1 + Math.random() * 2;
            graph.addEdge(currentId, nextId, weight);
            
            // Add some cross edges to non-adjacent vertices
            if (numVertices > 6) {
                // Connect to vertex across the circle (not for smaller circles)
                if (Math.random() < 0.3) {
                    int jumpSize = 2 + (int)(Math.random() * (numVertices / 2 - 1));
                    String farId = String.format("%c", 'A' + ((i + jumpSize) % numVertices));
                    double crossWeight = 2 + Math.random() * 3;
                    graph.addEdge(currentId, farId, crossWeight);
                }
            }
        }
        
        // Set start and end vertices (opposite sides of circle)
        graph.setStartVertex("A");
        int halfWay = numVertices / 2;
        graph.setEndVertex(String.format("%c", 'A' + halfWay));
    }
    
    /**
     * Create a random layout with the specified number of vertices
     */
    private void createRandomLayout(int numVertices) {
        // Create vertices with random positions
        for (int i = 0; i < numVertices; i++) {
            String id = String.format("%c", 'A' + i);
            double x = 100 + Math.random() * 600;
            double y = 100 + Math.random() * 400;
            graph.addVertex(id, x, y);
        }
        
        // Ensure minimum connectivity (connect each vertex to at least 2 others)
        for (int i = 0; i < numVertices; i++) {
            String currentId = String.format("%c", 'A' + i);
            
            // Connect to next vertex to ensure connectedness
            String nextId = String.format("%c", 'A' + ((i + 1) % numVertices));
            double weight = 1 + Math.random() * 2;
            graph.addEdge(currentId, nextId, weight);
            
            // Add a second random connection
            int randomVertex;
            do {
                randomVertex = (int)(Math.random() * numVertices);
            } while (randomVertex == i || randomVertex == (i + 1) % numVertices);
            
            String randomId = String.format("%c", 'A' + randomVertex);
            double randomWeight = 1 + Math.random() * 3;
            graph.addEdge(currentId, randomId, randomWeight);
            
            // Add some more random edges with lower probability
            if (Math.random() < 0.3) {
                int anotherVertex;
                do {
                    anotherVertex = (int)(Math.random() * numVertices);
                } while (anotherVertex == i || anotherVertex == (i + 1) % numVertices || anotherVertex == randomVertex);
                
                String anotherId = String.format("%c", 'A' + anotherVertex);
                double anotherWeight = 1 + Math.random() * 3;
                graph.addEdge(currentId, anotherId, anotherWeight);
            }
        }
        
        // Set start and end vertices
        graph.setStartVertex("A");
        graph.setEndVertex(String.format("%c", 'A' + (numVertices - 1)));
    }
    
    private void addRandomEdge(String from, String to) {
        double weight = 1.0 + Math.random() * 4.0; // Random weight between 1 and 5
        graph.addEdge(from, to, weight);
    }
    
    public void updateButtonStates() {
        boolean isRunning = algorithm != null && algorithm.isRunning();
        startButton.setDisable(false);
        stepButton.setDisable(false);
        algorithmComboBox.setDisable(isRunning);
        generateButton.setDisable(isRunning);
    }
    
    // Event listeners
    public void setSpeedChangeListener(Consumer<Integer> listener) {
        this.speedChangeListener = listener;
    }
    
    public void setStartClickListener(Consumer<Boolean> listener) {
        this.startClickListener = listener;
    }
    
    public void setStepClickListener(Runnable listener) {
        this.stepClickListener = listener;
    }
    
    public void setResetClickListener(Runnable listener) {
        this.resetClickListener = listener;
    }
    
    public void setRegenerateListener(Runnable listener) {
        this.regenerateListener = listener;
    }
    
    public void setBackClickListener(Runnable listener) {
        this.backClickListener = listener;
    }
    
    public void setAlgorithmChangeListener(Consumer<PathfindingAlgorithm> listener) {
        this.algorithmChangeListener = listener;
    }
    
    public PathfindingAlgorithm getAlgorithm() {
        return algorithm;
    }
    
    public int getSpeed() {
        return (int) speedSlider.getValue();
    }
    
    /**
     * Select an algorithm by type
     * 
     * @param type the algorithm type to select
     */
    public void selectAlgorithm(AlgorithmType type) {
        algorithmComboBox.setValue(type);
        createAlgorithm(type);
    }
} 