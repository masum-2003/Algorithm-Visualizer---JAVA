package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

/**
 * Implementation of Selection Sort algorithm
 */
public class SelectionSortAlgorithm extends SortingAlgorithm {
    private int currentIndex = 0;
    private int innerIndex = 0;
    private int minIndex = 0;
    private boolean isSearchingMin = false;
    private boolean isSwapping = false;
    
    public SelectionSortAlgorithm(ArrayModel arrayModel) {
        super(arrayModel);
    }
    
    @Override
    public void initialize() {
        arrayModel.reset();
        currentIndex = 0;
        innerIndex = 0;
        minIndex = 0;
        isSearchingMin = false;
        isSwapping = false;
        isInitialized = true;
        isRunning = true;
    }
    
    @Override
    public boolean step() {
        if (!isRunning) {
            return false;
        }
        
        if (currentIndex >= arrayModel.getSize() - 1) {
            // Algorithm complete, mark all elements as sorted
            arrayModel.markAllSorted();
            isRunning = false;
            
            // Notify callbacks with the final state
            notifyStepCallbacks(createStep("Selection Sort complete."));
            return false;
        }
        
        if (!isSearchingMin && !isSwapping) {
            // Start finding the minimum in the unsorted portion
            innerIndex = currentIndex + 1;
            minIndex = currentIndex;
            
            // Highlight current minimum
            arrayModel.highlight(minIndex);
            
            // Mark all elements before currentIndex as sorted
            for (int i = 0; i < currentIndex; i++) {
                arrayModel.markSorted(i);
            }
            
            isSearchingMin = true;
            
            // Notify callbacks with current state
            notifyStepCallbacks(createStep(
                "Finding minimum element starting from position " + currentIndex
            ));
            return true;
        }
        
        if (isSearchingMin) {
            if (innerIndex < arrayModel.getSize()) {
                // Compare current element with current minimum
                arrayModel.highlight(minIndex, innerIndex);
                
                int compareResult = arrayModel.compare(innerIndex, minIndex);
                
                notifyStepCallbacks(createStep(
                    "Comparing element at position " + innerIndex + 
                    " (" + arrayModel.get(innerIndex) + ") with current minimum at position " + 
                    minIndex + " (" + arrayModel.get(minIndex) + ")"
                ));
                
                // If current element is smaller, update minimum
                if (compareResult < 0) {
                    minIndex = innerIndex;
                    
                    // Update highlight to show new minimum
                    arrayModel.highlight(minIndex);
                    
                    notifyStepCallbacks(createStep(
                        "Found new minimum " + arrayModel.get(minIndex) + " at position " + minIndex
                    ));
                }
                
                // Move to next element
                innerIndex++;
                return true;
            } else {
                // Done searching, prepare to swap
                isSearchingMin = false;
                isSwapping = true;
                return true;
            }
        }
        
        if (isSwapping) {
            // Highlight elements to be swapped
            arrayModel.highlight(currentIndex, minIndex);
            
            if (currentIndex != minIndex) {
                // Swap current element with minimum
                arrayModel.swap(currentIndex, minIndex);
                
                notifyStepCallbacks(createStep(
                    "Swapping element at position " + currentIndex + 
                    " with minimum at position " + minIndex
                ));
            } else {
                notifyStepCallbacks(createStep(
                    "Current element at position " + currentIndex + 
                    " is already the minimum, no swap needed"
                ));
            }
            
            // Mark the current position as sorted
            arrayModel.markSorted(currentIndex);
            
            // Move to next position
            currentIndex++;
            isSwapping = false;
            
            return true;
        }
        
        return false;
    }
    
    @Override
    public void run() {
        initialize();
        
        while (step()) {
            // Continue stepping until algorithm is complete
        }
    }
    
    private AlgorithmStep createStep(String description) {
        return new AlgorithmStep(
            arrayModel.getArray(),
            null, // Highlighted indices are managed by ArrayModel
            null, // Sorted indices are managed by ArrayModel
            description,
            arrayModel.getComparisons(),
            arrayModel.getSwaps()
        );
    }
} 