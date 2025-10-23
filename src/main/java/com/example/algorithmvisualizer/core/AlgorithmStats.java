package com.example.algorithmvisualizer.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks statistics for algorithm execution.
 */
public class AlgorithmStats {
    private int comparisons;
    private int swaps;
    private int steps;
    private long startTime;
    private long endTime;
    private boolean running;
    
    private List<StatsListener> listeners = new ArrayList<>();
    
    public AlgorithmStats() {
        reset();
    }
    
    /**
     * Resets all statistics.
     */
    public void reset() {
        comparisons = 0;
        swaps = 0;
        steps = 0;
        startTime = 0;
        endTime = 0;
        running = false;
        notifyListeners();
    }
    
    /**
     * Records the start of an algorithm.
     */
    public void startAlgorithm() {
        reset();
        startTime = System.currentTimeMillis();
        running = true;
        notifyListeners();
    }
    
    /**
     * Records the end of an algorithm.
     */
    public void endAlgorithm() {
        if (running) {
            endTime = System.currentTimeMillis();
            running = false;
            notifyListeners();
        }
    }
    
    /**
     * Records a comparison operation.
     */
    public void incrementComparisons() {
        comparisons++;
        notifyListeners();
    }
    
    /**
     * Records a swap operation.
     */
    public void incrementSwaps() {
        swaps++;
        notifyListeners();
    }
    
    /**
     * Records a step (iteration) in the algorithm.
     */
    public void incrementSteps() {
        steps++;
        notifyListeners();
    }
    
    /**
     * Gets the number of comparisons.
     */
    public int getComparisons() {
        return comparisons;
    }
    
    /**
     * Gets the number of swaps.
     */
    public int getSwaps() {
        return swaps;
    }
    
    /**
     * Gets the number of steps taken.
     */
    public int getSteps() {
        return steps;
    }
    
    /**
     * Gets the elapsed time in milliseconds.
     */
    public long getElapsedTimeMs() {
        if (startTime == 0) {
            return 0;
        }
        
        if (running) {
            return System.currentTimeMillis() - startTime;
        } else {
            return endTime - startTime;
        }
    }
    
    /**
     * Gets the formatted stats string.
     */
    public String getStatsString() {
        double seconds = getElapsedTimeMs() / 1000.0;
        return String.format("Steps: %d | Comparisons: %d | Swaps: %d | Time: %.2f s", 
                            steps, comparisons, swaps, seconds);
    }
    
    /**
     * Adds a listener for statistics updates.
     */
    public void addListener(StatsListener listener) {
        listeners.add(listener);
    }
    
    /**
     * Removes a listener.
     */
    public void removeListener(StatsListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * Notifies all listeners of a statistics update.
     */
    private void notifyListeners() {
        for (StatsListener listener : listeners) {
            listener.onStatsUpdated(this);
        }
    }
    
    /**
     * Interface for statistics update listeners.
     */
    public interface StatsListener {
        void onStatsUpdated(AlgorithmStats stats);
    }
} 