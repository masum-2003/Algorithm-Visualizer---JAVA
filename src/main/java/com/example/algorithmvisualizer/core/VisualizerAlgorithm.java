package com.example.algorithmvisualizer.core;

/**
 * Interface for algorithms that can be visualized by the application.
 * Each algorithm works on a specific type of DataModel.
 */
public interface VisualizerAlgorithm {
    /**
     * Returns the name of the algorithm for display in the UI.
     */
    String getName();
    
    /**
     * Initializes the algorithm with the data model to work on.
     */
    void initialize(DataModel model);
    
    /**
     * Executes a single step of the algorithm.
     * @return true if the algorithm has more steps, false if it's completed
     */
    boolean step();
    
    /**
     * Resets the algorithm to its initial state.
     */
    void reset();
} 