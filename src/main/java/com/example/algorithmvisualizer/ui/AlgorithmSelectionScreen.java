package com.example.algorithmvisualizer.ui;

import com.example.algorithmvisualizer.pathfinding.PathfindingVisualizer;
import com.example.algorithmvisualizer.sorting.SortingVisualizer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Selection screen for choosing algorithm types and specific algorithms
 */
public class AlgorithmSelectionScreen {
    private final Stage primaryStage;
    private ComboBox<AlgorithmType> algorithmTypeComboBox;
    private ComboBox<String> specificAlgorithmComboBox;
    
    public enum AlgorithmType {
        PATHFINDING("Pathfinding Algorithms"),
        SORTING("Sorting Algorithms");
        
        private final String displayName;
        
        AlgorithmType(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public AlgorithmSelectionScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    public void show() {
        // Create root pane
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.getStyleClass().add("selection-screen");
        
        // Title
        Text title = new Text("Algorithm Visualizer");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.getStyleClass().add("selection-title");
        VBox titleBox = new VBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(20));
        
        // Selection box
        VBox selectionBox = new VBox(20);
        selectionBox.setAlignment(Pos.CENTER);
        selectionBox.getStyleClass().add("selection-box");
        
        // Algorithm type selection
        Label algorithmTypeLabel = new Label("Select Algorithm Type:");
        algorithmTypeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        algorithmTypeLabel.getStyleClass().add("selection-label");
        
        algorithmTypeComboBox = new ComboBox<>();
        algorithmTypeComboBox.getItems().addAll(AlgorithmType.values());
        algorithmTypeComboBox.setPrefWidth(250);
        algorithmTypeComboBox.setOnAction(e -> updateSpecificAlgorithms());
        
        // Specific algorithm selection
        Label specificAlgorithmLabel = new Label("Select Specific Algorithm:");
        specificAlgorithmLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        specificAlgorithmLabel.getStyleClass().add("selection-label");
        
        specificAlgorithmComboBox = new ComboBox<>();
        specificAlgorithmComboBox.setPrefWidth(250);
        specificAlgorithmComboBox.setDisable(true);
        
        // Start button
        Button startButton = new Button("Start Visualization");
        startButton.setPrefWidth(200);
        startButton.setPrefHeight(40);
        startButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        startButton.getStyleClass().add("start-button");
        startButton.setOnAction(e -> launchSelectedAlgorithm());
        startButton.setDisable(true);
        
        // Enable start button when specific algorithm is selected
        specificAlgorithmComboBox.setOnAction(e -> startButton.setDisable(specificAlgorithmComboBox.getValue() == null));
        
        // Add components to selection box
        selectionBox.getChildren().addAll(
            algorithmTypeLabel, algorithmTypeComboBox,
            specificAlgorithmLabel, specificAlgorithmComboBox,
            startButton
        );
        
        root.setTop(titleBox);
        root.setCenter(selectionBox);
        
        // Create scene
        Scene scene = new Scene(root, 600, 400);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        
        // Set stage
        primaryStage.setTitle("Algorithm Visualizer");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }
    
    private void updateSpecificAlgorithms() {
        AlgorithmType selectedType = algorithmTypeComboBox.getValue();
        specificAlgorithmComboBox.getItems().clear();
        
        if (selectedType == null) {
            specificAlgorithmComboBox.setDisable(true);
            return;
        }
        
        specificAlgorithmComboBox.setDisable(false);
        
        switch (selectedType) {
            case PATHFINDING:
                specificAlgorithmComboBox.getItems().addAll(
                    "Dijkstra's Algorithm",
                    "A* Algorithm",
                    "Breadth-First Search",
                    "Depth-First Search",
                    "Greedy Best-First Search",
                    "Bellman-Ford Algorithm",
                    "Floyd-Warshall Algorithm"
                );
                break;
                
            case SORTING:
                specificAlgorithmComboBox.getItems().addAll(
                    "Bubble Sort",
                    "Quick Sort",
                    "Merge Sort",
                    "Insertion Sort",
                    "Selection Sort",
                    "Heap Sort"
                );
                break;
        }
    }
    
    private void launchSelectedAlgorithm() {
        AlgorithmType algorithmType = algorithmTypeComboBox.getValue();
        String specificAlgorithm = specificAlgorithmComboBox.getValue();
        
        if (algorithmType == null || specificAlgorithm == null) {
            return;
        }
        
        // Close the current stage
        primaryStage.close();
        
        // Launch the selected visualization
        Stage newStage = new Stage();
        newStage.setResizable(true);
        
        switch (algorithmType) {
            case PATHFINDING:
                PathfindingVisualizer pathfindingVisualizer = new PathfindingVisualizer();
                pathfindingVisualizer.start(newStage, specificAlgorithm);
                break;
                
            case SORTING:
                SortingVisualizer sortingVisualizer = new SortingVisualizer();
                sortingVisualizer.start(newStage, specificAlgorithm);
                break;
        }
    }
} 