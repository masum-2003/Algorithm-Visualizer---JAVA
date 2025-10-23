package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

/**
 * Implementation of Insertion Sort algorithm
 */
public class InsertionSortAlgorithm extends SortingAlgorithm {
    private int currentIndex = 1;
    private int innerIndex = 0;
    private boolean isComparing = false;
    private boolean isInserting = false;
    private boolean hasFoundInsertionPoint = false;
    
    public InsertionSortAlgorithm(ArrayModel arrayModel) {
        super(arrayModel);
    }
    
    @Override
    public void initialize() {
        arrayModel.reset();
        currentIndex = 1;
        innerIndex = 0;
        isComparing = false;
        isInserting = false;
        hasFoundInsertionPoint = false;
        isInitialized = true;
        isRunning = true;
    }
    
    @Override
    public boolean step() {
        if (!isRunning) {
            return false;
        }
        
        if (currentIndex >= arrayModel.getSize()) {
            // Algorithm complete, mark all elements as sorted
            arrayModel.markAllSorted();
            isRunning = false;
            
            // Notify callbacks with the final state
            notifyStepCallbacks(createStep("Insertion Sort complete."));
            return false;
        }
        
        if (!isComparing && !isInserting) {
            // Start processing current element
            innerIndex = currentIndex;
            
            // Highlight current element to be inserted
            arrayModel.highlight(currentIndex);
            
            // Mark all elements before currentIndex as sorted
            for (int i = 0; i < currentIndex; i++) {
                arrayModel.markSorted(i);
            }
            
            isComparing = true;
            hasFoundInsertionPoint = false;
            
            // Notify callbacks with current state
            notifyStepCallbacks(createStep(
                "Starting to insert element at position " + currentIndex + " with value " + arrayModel.get(currentIndex)
            ));
            return true;
        }
        
        if (isComparing) {
            if (innerIndex > 0 && arrayModel.compare(innerIndex - 1, innerIndex) > 0) {
                // Need to swap - the element to the left is greater
                arrayModel.highlight(innerIndex - 1, innerIndex);
                
                notifyStepCallbacks(createStep(
                    "Comparing element at position " + (innerIndex - 1) + 
                    " (" + arrayModel.get(innerIndex - 1) + ") with element at position " + 
                    innerIndex + " (" + arrayModel.get(innerIndex) + ")"
                ));
                
                isComparing = false;
                isInserting = true;
                return true;
            } else {
                // Element is in the correct position
                hasFoundInsertionPoint = true;
                isComparing = false;
                
                // Highlight the current position
                arrayModel.highlight(innerIndex);
                
                notifyStepCallbacks(createStep(
                    "Element " + arrayModel.get(innerIndex) + 
                    " is in the correct position at index " + innerIndex
                ));
                
                // The element is already in the correct position
                // Mark it as sorted
                arrayModel.markSorted(innerIndex);
                
                // Move to next unsorted element
                currentIndex++;
                isInserting = false;
                return true;
            }
        }
        
        if (isInserting) {
            // Perform the swap
            arrayModel.swap(innerIndex, innerIndex - 1);
            
            // Update highlight
            arrayModel.highlight(innerIndex - 1);
            
            notifyStepCallbacks(createStep(
                "Swapping element at position " + innerIndex + 
                " with element at position " + (innerIndex - 1)
            ));
            
            // Move to the next element to the left for comparison
            innerIndex--;
            isComparing = true;
            isInserting = false;
            
            if (innerIndex == 0) {
                // We've reached the leftmost position, so element is now sorted
                hasFoundInsertionPoint = true;
                isComparing = false;
                
                // Mark the element as sorted
                arrayModel.markSorted(innerIndex);
                
                // Move to next unsorted element
                currentIndex++;
                isInserting = false;
                
                notifyStepCallbacks(createStep(
                    "Element inserted at the beginning of the array"
                ));
            }
            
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