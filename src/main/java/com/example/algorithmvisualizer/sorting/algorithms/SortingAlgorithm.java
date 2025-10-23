package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base class for all sorting algorithms
 */
public abstract class SortingAlgorithm {
    protected ArrayModel arrayModel;
    protected final List<Consumer<AlgorithmStep>> stepCallbacks = new ArrayList<>();
    protected boolean isRunning = false;
    protected boolean isInitialized = false;
    
    public SortingAlgorithm(ArrayModel arrayModel) {
        this.arrayModel = arrayModel;
    }
    
    /**
     * Execute a single step of the algorithm
     * @return true if the algorithm should continue, false if it's done
     */
    public abstract boolean step();
    
    /**
     * Run the algorithm to completion
     */
    public abstract void run();
    
    /**
     * Initialize the algorithm
     */
    public abstract void initialize();
    
    /**
     * Reset the algorithm state
     */
    public void reset() {
        arrayModel.reset();
        isRunning = false;
        isInitialized = false;
    }
    
    /**
     * Add a callback that will be called on each step of the algorithm
     * @param callback function that takes the current algorithm step
     */
    public void addStepCallback(Consumer<AlgorithmStep> callback) {
        stepCallbacks.add(callback);
    }
    
    /**
     * Notify all callbacks of the current step
     * @param step current algorithm step
     */
    protected void notifyStepCallbacks(AlgorithmStep step) {
        for (Consumer<AlgorithmStep> callback : stepCallbacks) {
            callback.accept(step);
        }
    }
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public void setRunning(boolean running) {
        isRunning = running;
    }
    
    /**
     * Represents one step of the sorting algorithm for visualization
     */
    public static class AlgorithmStep {
        private final int[] array;
        private final int[] highlightedIndices;
        private final int[] sortedIndices;
        private final String description;
        private final int comparisons;
        private final int swaps;
        
        public AlgorithmStep(int[] array, int[] highlightedIndices, int[] sortedIndices, 
                            String description, int comparisons, int swaps) {
            this.array = array;
            this.highlightedIndices = highlightedIndices;
            this.sortedIndices = sortedIndices;
            this.description = description;
            this.comparisons = comparisons;
            this.swaps = swaps;
        }
        
        public int[] getArray() {
            return array.clone();
        }
        
        public int[] getHighlightedIndices() {
            return highlightedIndices != null ? highlightedIndices.clone() : new int[0];
        }
        
        public int[] getSortedIndices() {
            return sortedIndices != null ? sortedIndices.clone() : new int[0];
        }
        
        public String getDescription() {
            return description;
        }
        
        public int getComparisons() {
            return comparisons;
        }
        
        public int getSwaps() {
            return swaps;
        }
    }
} 