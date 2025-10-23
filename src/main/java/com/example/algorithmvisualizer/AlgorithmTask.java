package com.example.algorithmvisualizer;

import com.example.algorithmvisualizer.core.DataModel;
import com.example.algorithmvisualizer.core.VisualizerAlgorithm;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;

/**
 * Background task for running visualization algorithms.
 */
public class AlgorithmTask extends Task<Void> {
    private final VisualizerAlgorithm algorithm;
    private final DataModel model;
    private final double speed;
    private Runnable visualizationUpdateCallback;
    
    private static final long BASE_DELAY_MS = 500; // Base delay is 500ms
    
    /**
     * Creates a new algorithm task.
     * 
     * @param algorithm The algorithm to run
     * @param model The data model to operate on
     * @param speed The visualization speed multiplier (0.1x to 2.0x)
     */
    public AlgorithmTask(VisualizerAlgorithm algorithm, DataModel model, double speed) {
        this.algorithm = algorithm;
        this.model = model;
        this.speed = speed;
        
        // Initialization is now done in the AlgorithmVisualizerApp class
    }
    
    /**
     * Sets a callback to be invoked when the visualization needs to be updated.
     * 
     * @param callback The callback to run on the JavaFX application thread
     */
    public void setOnVisualizationUpdate(Runnable callback) {
        this.visualizationUpdateCallback = callback;
    }
    
    /**
     * Checks if the task is currently executing.
     */
    public boolean isExecuting() {
        return getState() == Worker.State.RUNNING;
    }
    
    @Override
    protected Void call() throws Exception {
        boolean hasMoreSteps = true;
        
        while (hasMoreSteps && !isCancelled()) {
            // Calculate delay based on speed
            long delay = (long) (BASE_DELAY_MS / speed);
            
            // Run one step of the algorithm
            hasMoreSteps = algorithm.step();
            
            // Update the UI
            Platform.runLater(() -> {
                // Call the visualization update callback if it exists
                if (visualizationUpdateCallback != null) {
                    visualizationUpdateCallback.run();
                }
                updateValue(null); // Trigger value change to notify observers
            });
            
            // Wait according to speed
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                if (isCancelled()) {
                    break;
                }
            }
        }
        
        return null;
    }
} 