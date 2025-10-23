package com.example.algorithmvisualizer.sorting;

import com.example.algorithmvisualizer.sorting.algorithms.BubbleSortAlgorithm;
import com.example.algorithmvisualizer.sorting.algorithms.HeapSortAlgorithm;
import com.example.algorithmvisualizer.sorting.algorithms.InsertionSortAlgorithm;
import com.example.algorithmvisualizer.sorting.algorithms.MergeSortAlgorithm;
import com.example.algorithmvisualizer.sorting.algorithms.QuickSortAlgorithm;
import com.example.algorithmvisualizer.sorting.algorithms.SelectionSortAlgorithm;
import com.example.algorithmvisualizer.sorting.algorithms.SortingAlgorithm;
import com.example.algorithmvisualizer.sorting.model.ArrayModel;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Main application class for the Sorting Visualizer.
 */
public class SortingVisualizer extends Application {
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 800;
    private static final int DEFAULT_ARRAY_SIZE = 20;
    private static final int MIN_ARRAY_SIZE = 10;
    private static final int MAX_ARRAY_SIZE = 30;
    
    private ArrayModel arrayModel;
    private SortingAlgorithm algorithm;
    private Canvas canvas;
    private GraphicsContext gc;
    private Timeline timeline;
    private int speed = 40; // Default speed
    private Label comparisonsLabel;
    private Label swapsLabel;
    private Label statusLabel;
    private boolean isRunning = false;
    
    @Override
    public void start(Stage primaryStage) {
        // Create the model with default array size
        arrayModel = new ArrayModel(DEFAULT_ARRAY_SIZE);
        algorithm = new BubbleSortAlgorithm(arrayModel);
        
        // Create the UI
        createUI(primaryStage);
    }
    
    /**
     * Start the application with a specific algorithm
     * 
     * @param primaryStage the primary stage
     * @param algorithmName the name of the algorithm to use
     */
    public void start(Stage primaryStage, String algorithmName) {
        // Create the model with default array size
        arrayModel = new ArrayModel(DEFAULT_ARRAY_SIZE);
        
        // Create the algorithm based on the name
        algorithm = createAlgorithm(algorithmName);
        
        // Create the UI
        createUI(primaryStage);
    }
    
    /**
     * Create the algorithm based on the name
     * 
     * @param algorithmName the name of the algorithm
     * @return the created algorithm
     */
    private SortingAlgorithm createAlgorithm(String algorithmName) {
        return switch (algorithmName) {
            case "Bubble Sort" -> new BubbleSortAlgorithm(arrayModel);
            case "Quick Sort" -> new QuickSortAlgorithm(arrayModel);
            case "Merge Sort" -> new MergeSortAlgorithm(arrayModel);
            case "Insertion Sort" -> new InsertionSortAlgorithm(arrayModel);
            case "Selection Sort" -> new SelectionSortAlgorithm(arrayModel);
            case "Heap Sort" -> new HeapSortAlgorithm(arrayModel);
            default -> new BubbleSortAlgorithm(arrayModel);
        };
    }
    
    /**
     * Create the UI components
     * 
     * @param primaryStage the primary stage
     */
    private void createUI(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-container");
        
        // Create the canvas for array visualization
        canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT - 150);
        gc = canvas.getGraphicsContext2D();
        
        // Wrap canvas in a styled pane
        Pane canvasWrapper = new Pane(canvas);
        canvasWrapper.getStyleClass().add("array-canvas");
        
        // Create control panel
        VBox controlPanel = createControlPanel();
        
        // Create info panel
        VBox infoPanel = createInfoPanel();
        
        // Layout
        root.setTop(controlPanel);
        root.setCenter(canvasWrapper);
        root.setRight(infoPanel);
        
        // Create scene
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        
        // Configure stage
        primaryStage.setTitle("Sorting Algorithm Visualizer");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        
        // Handle resize events
        canvas.widthProperty().bind(canvasWrapper.widthProperty());
        canvas.heightProperty().bind(canvasWrapper.heightProperty());
        canvasWrapper.prefWidthProperty().bind(root.widthProperty().subtract(infoPanel.getPrefWidth()));
        canvasWrapper.prefHeightProperty().bind(root.heightProperty().subtract(controlPanel.getPrefHeight()));
        
        // Initialize timeline with default speed
        int durationMs = 1000 - speed * 9;
        timeline = new Timeline(
            new KeyFrame(Duration.millis(durationMs), e -> stepAlgorithm())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        
        // Initial visualization
        drawArray();
        
        // Add step callback
        algorithm.addStepCallback(step -> {
            javafx.application.Platform.runLater(() -> {
                drawArray();
                updateInfo(step.getDescription());
                
                // If algorithm is complete, stop the animation
                if (!algorithm.isRunning()) {
                    pauseAlgorithm();
                    arrayModel.markAllSorted();
                    drawArray();
                    updateInfo("Sorting complete!");
                }
            });
        });
        
        primaryStage.show();
    }
    
    /**
     * Create the control panel
     * 
     * @return the control panel
     */
    private VBox createControlPanel() {
        VBox controlPanel = new VBox(10);
        controlPanel.setPadding(new Insets(15));
        controlPanel.setPrefHeight(120);
        controlPanel.setAlignment(Pos.CENTER);
        
        // Title
        Text title = new Text("Sorting Algorithm Visualizer");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        
        // Algorithm selection
        HBox algorithmBox = new HBox(10);
        algorithmBox.setAlignment(Pos.CENTER);
        
        Label algorithmLabel = new Label("Algorithm:");
        ComboBox<String> algorithmComboBox = new ComboBox<>();
        algorithmComboBox.getItems().addAll(
            "Bubble Sort",
            "Quick Sort",
            "Merge Sort",
            "Insertion Sort",
            "Selection Sort",
            "Heap Sort"
            // Add other algorithms as they are implemented
        );
        algorithmComboBox.setValue("Bubble Sort");
        algorithmComboBox.setOnAction(e -> {
            String selected = algorithmComboBox.getValue();
            algorithm = createAlgorithm(selected);
            resetAlgorithm();
        });
        
        // Array size control
        Label sizeLabel = new Label("Array Size:");
        Slider sizeSlider = new Slider(MIN_ARRAY_SIZE, MAX_ARRAY_SIZE, DEFAULT_ARRAY_SIZE);
        sizeSlider.setShowTickLabels(true);
        sizeSlider.setShowTickMarks(true);
        sizeSlider.setMajorTickUnit(5);
        sizeSlider.setMinorTickCount(4);
        sizeSlider.setSnapToTicks(true);
        sizeSlider.setBlockIncrement(1);
        
        // Speed control
        Label speedLabel = new Label("Speed:");
        Slider speedSlider = new Slider(1, 100, speed);
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            speed = newVal.intValue();
            updateSpeed();
        });
        
        // Control buttons
        Button generateButton = new Button("Generate New Array");
        generateButton.setOnAction(e -> {
            arrayModel.generateRandomArray((int) sizeSlider.getValue(), 1, 100);
            resetAlgorithm();
        });
        
        Button startButton = new Button("Start");
        startButton.setOnAction(e -> {
            if (isRunning) {
                pauseAlgorithm();
                startButton.setText("Start");
            } else {
                startAlgorithm();
                startButton.setText("Pause");
            }
        });
        
        Button stepButton = new Button("Step");
        stepButton.setOnAction(e -> stepAlgorithm());
        
        Button resetButton = new Button("Reset");
        resetButton.setOnAction(e -> {
            resetAlgorithm();
            startButton.setText("Start");
        });
        resetButton.getStyleClass().add("reset-button");
        
        // Back button
        Button backButton = new Button("\u2190 Back to Selection");
        backButton.setOnAction(e -> returnToSelectionScreen());
        backButton.getStyleClass().add("back-button");
        
        // First row of controls
        HBox topControls = new HBox(15);
        topControls.setAlignment(Pos.CENTER);
        topControls.getChildren().addAll(
            algorithmLabel, algorithmComboBox,
            sizeLabel, sizeSlider,
            speedLabel, speedSlider
        );
        
        // Second row with buttons
        HBox buttonControls = new HBox(15);
        buttonControls.setAlignment(Pos.CENTER);
        buttonControls.getChildren().addAll(
            generateButton, startButton, stepButton, resetButton
        );
        
        // Third row with back button
        HBox backButtonRow = new HBox();
        backButtonRow.setAlignment(Pos.CENTER);
        backButtonRow.getChildren().add(backButton);
        
        controlPanel.getChildren().addAll(title, topControls, buttonControls, backButtonRow);
        
        return controlPanel;
    }
    
    /**
     * Create the information panel
     * 
     * @return the information panel
     */
    private VBox createInfoPanel() {
        VBox infoPanel = new VBox(10);
        infoPanel.setPadding(new Insets(15));
        infoPanel.setPrefWidth(250);
        infoPanel.getStyleClass().add("info-panel");
        
        // Statistics labels
        comparisonsLabel = new Label("Comparisons: 0");
        swapsLabel = new Label("Swaps: 0");
        statusLabel = new Label("Click Start or Step to begin");
        statusLabel.setWrapText(true);
        
        // Create statistics section
        VBox statsBox = new VBox(5);
        Label statsTitle = new Label("Statistics:");
        statsTitle.getStyleClass().add("title");
        statsBox.getChildren().addAll(
            statsTitle,
            comparisonsLabel,
            swapsLabel
        );
        
        // Create status section
        VBox statusBox = new VBox(5);
        Label statusTitle = new Label("Status:");
        statusTitle.getStyleClass().add("title");
        statusBox.getChildren().addAll(
            statusTitle,
            statusLabel
        );
        
        // Add sections to panel
        infoPanel.getChildren().addAll(statsBox, statusBox);
        
        return infoPanel;
    }
    
    /**
     * Draw the array on the canvas
     */
    private void drawArray() {
        // Clear the canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        int[] array = arrayModel.getArray();
        int size = array.length;
        
        // Find the maximum value to scale the bars
        int maxValue = 1;
        for (int value : array) {
            maxValue = Math.max(maxValue, value);
        }
        
        // Calculate bar width and height scale
        double barWidth = canvas.getWidth() / size;
        // Ensure we leave more space at the top for text
        double heightScale = (canvas.getHeight() - 60) / maxValue;
        
        // Set text font based on bar width
        double fontSize = Math.min(16, barWidth / 2);
        gc.setFont(new Font(fontSize));
        
        // Draw each bar
        for (int i = 0; i < size; i++) {
            // Calculate position and dimensions
            double x = i * barWidth;
            double barHeight = Math.max(array[i] * heightScale, 10); // Ensure minimum bar height
            double y = canvas.getHeight() - barHeight;
            
            // Choose color based on state
            if (arrayModel.isSorted(i)) {
                // Use success color for sorted elements
                gc.setFill(Color.web("#2ecc71"));
            } else if (arrayModel.isHighlighted(i)) {
                // Use accent color for highlighted elements
                gc.setFill(Color.web("#e74c3c"));
            } else {
                // Use secondary color for normal elements
                gc.setFill(Color.web("#3498db"));
            }
            
            // Draw the bar with a consistent border to improve visibility
            gc.fillRect(x + 1, y, barWidth - 2, barHeight);
            
            // Display the value number on top of each bar
            gc.setFill(Color.web("#2c3e50")); // Dark text color
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

            // Always show numbers since we've reduced the maximum array size
            gc.fillText(
                Integer.toString(array[i]), 
                x + barWidth / 2, 
                y - 5
            );
        }
        
        // Update statistics
        comparisonsLabel.setText("Comparisons: " + arrayModel.getComparisons());
        swapsLabel.setText("Swaps: " + arrayModel.getSwaps());
    }
    
    /**
     * Update the information panel with status
     * 
     * @param status the current status
     */
    private void updateInfo(String status) {
        statusLabel.setText(status);
    }
    
    /**
     * Start the algorithm animation
     */
    private void startAlgorithm() {
        // Initialize if needed
        if (!algorithm.isRunning()) {
            algorithm.initialize();
            algorithm.setRunning(true);
        }
        
        // Set animation speed
        updateSpeed();
        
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
     * Reset the algorithm
     */
    private void resetAlgorithm() {
        pauseAlgorithm();
        
        // Reset the model and algorithm
        arrayModel.reset();
        algorithm.reset();
        
        // Update the view
        drawArray();
        updateInfo("Reset complete. Click Start or Step to begin.");
    }
    
    /**
     * Execute a single step of the algorithm
     */
    private void stepAlgorithm() {
        // If not running, initialize
        if (!algorithm.isRunning()) {
            algorithm.initialize();
            algorithm.setRunning(true);
        }
        
        // Execute one step
        boolean continued = algorithm.step();
        
        // Force a UI update if the algorithm doesn't call back
        if (continued && !algorithm.isRunning()) {
            drawArray();
            updateInfo("Algorithm complete");
        }
    }
    
    /**
     * Update animation speed
     */
    private void updateSpeed() {
        // Convert speed (1-100) to milliseconds (1000-100)
        int durationMs = 1000 - speed * 9;
        
        if (timeline != null) {
            // Store current state
            boolean wasRunning = isRunning;
            
            // Stop current timeline
            timeline.stop();
            
            // Update the duration of the keyframe
            timeline.getKeyFrames().clear();
            timeline.getKeyFrames().add(
                new KeyFrame(Duration.millis(durationMs), e -> stepAlgorithm())
            );
            
            // Resume if it was running
            if (wasRunning) {
                timeline.play();
            }
        } else {
            // Create new timeline with updated speed if it doesn't exist
            timeline = new Timeline(
                new KeyFrame(Duration.millis(durationMs), e -> stepAlgorithm())
            );
            timeline.setCycleCount(Animation.INDEFINITE);
        }
    }
    
    /**
     * Return to the algorithm selection screen
     */
    private void returnToSelectionScreen() {
        // Stop any running animation
        pauseAlgorithm();
        
        // Close the current stage
        Stage currentStage = (Stage) canvas.getScene().getWindow();
        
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
     * Main method
     */
    public static void main(String[] args) {
        launch(args);
    }
} 