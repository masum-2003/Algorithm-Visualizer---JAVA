package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

/**
 * Implementation of Bubble Sort algorithm
 * Time Complexity: O(n²) in worst and average cases
 * Space Complexity: O(1)
 */
public class BubbleSortAlgorithm extends SortingAlgorithm {
    private int currentPass = 0;
    private int currentIndex = 0;
    private boolean swapped = false;
    
    public BubbleSortAlgorithm(ArrayModel arrayModel) {
        super(arrayModel);
    }
    
    @Override
    public void initialize() {
        if (isInitialized) {
            reset();
        }
        
        currentPass = 0;
        currentIndex = 0;
        swapped = false;
        isInitialized = true;
        
        // Notify initial state
        notifyStepCallbacks(new AlgorithmStep(
            arrayModel.getArray(),
            new int[]{0, 1},
            new int[]{},
            "Starting Bubble Sort. Will compare adjacent elements and swap if they are in wrong order.",
            arrayModel.getComparisons(),
            arrayModel.getSwaps()
        ));
    }
    
    @Override
    public boolean step() {
        if (!isInitialized) {
            initialize();
            return true;
        }
        
        int size = arrayModel.getSize();
        
        // If we've gone through all passes, we're done
        if (currentPass >= size - 1) {
            arrayModel.markAllSorted();
            
            notifyStepCallbacks(new AlgorithmStep(
                arrayModel.getArray(),
                new int[]{},
                createRangeArray(0, size - 1),
                "Array is sorted! Bubble Sort complete. Performed " + 
                arrayModel.getComparisons() + " comparisons and " + 
                arrayModel.getSwaps() + " swaps.",
                arrayModel.getComparisons(),
                arrayModel.getSwaps()
            ));
            
            isRunning = false;
            return false;
        }
        
        // If we've gone through the current pass
        if (currentIndex >= size - currentPass - 1) {
            // Mark the last element in this pass as sorted
            arrayModel.markSorted(size - currentPass - 1);
            
            // If no swaps occurred in this pass, the array is sorted
            if (!swapped) {
                // Mark all remaining elements as sorted
                for (int i = 0; i < size - currentPass - 1; i++) {
                    arrayModel.markSorted(i);
                }
                
                notifyStepCallbacks(new AlgorithmStep(
                    arrayModel.getArray(),
                    new int[]{},
                    createRangeArray(0, size - 1),
                    "No swaps in this pass, which means the array is sorted! " +
                    "Early termination of Bubble Sort. Performed " + 
                    arrayModel.getComparisons() + " comparisons and " + 
                    arrayModel.getSwaps() + " swaps.",
                    arrayModel.getComparisons(),
                    arrayModel.getSwaps()
                ));
                
                isRunning = false;
                return false;
            }
            
            // Move to next pass
            currentPass++;
            currentIndex = 0;
            swapped = false;
            
            notifyStepCallbacks(new AlgorithmStep(
                arrayModel.getArray(),
                new int[]{currentIndex, currentIndex + 1},
                createRangeArray(size - currentPass, size - 1),
                "Completed pass " + currentPass + " of " + (size - 1) + ". " +
                "Elements from position " + (size - currentPass) + " to " + (size - 1) + " are now sorted.",
                arrayModel.getComparisons(),
                arrayModel.getSwaps()
            ));
            
            return true;
        }
        
        // Compare adjacent elements
        arrayModel.highlight(currentIndex, currentIndex + 1);
        int compareResult = arrayModel.compare(currentIndex, currentIndex + 1);
        
        StringBuilder description = new StringBuilder();
        description.append("Comparing elements at positions ")
                  .append(currentIndex).append(" (").append(arrayModel.get(currentIndex)).append(") and ")
                  .append(currentIndex + 1).append(" (").append(arrayModel.get(currentIndex + 1)).append("). ");
        
        // If the elements are in wrong order, swap them
        if (compareResult > 0) {
            arrayModel.swap(currentIndex, currentIndex + 1);
            swapped = true;
            description.append("Swapped because ").append(arrayModel.get(currentIndex + 1))
                      .append(" < ").append(arrayModel.get(currentIndex)).append(".");
        } else {
            description.append("No swap needed as they are in correct order.");
        }
        
        // Notify step
        notifyStepCallbacks(new AlgorithmStep(
            arrayModel.getArray(),
            new int[]{currentIndex, currentIndex + 1},
            createRangeArray(size - currentPass, size - 1),
            description.toString(),
            arrayModel.getComparisons(),
            arrayModel.getSwaps()
        ));
        
        // Move to next pair of elements
        currentIndex++;
        
        return true;
    }
    
    @Override
    public void run() {
        initialize();
        
        while (step()) {
            // Continue stepping until done
        }
    }
    
    @Override
    public void reset() {
        super.reset();
        currentPass = 0;
        currentIndex = 0;
        swapped = false;
    }
    
    /**
     * Utility method to create an array of consecutive integers
     */
    private int[] createRangeArray(int start, int end) {
        if (start > end) {
            return new int[0];
        }
        
        int[] range = new int[end - start + 1];
        for (int i = 0; i < range.length; i++) {
            range[i] = start + i;
        }
        return range;
    }
} 