package com.example.algorithmvisualizer;

import com.example.algorithmvisualizer.ui.AlgorithmSelectionScreen;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the Algorithm Visualizer application
 */
public class AlgorithmVisualizerApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        // Create and show the selection screen
        AlgorithmSelectionScreen selectionScreen = new AlgorithmSelectionScreen(primaryStage);
        selectionScreen.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
} 