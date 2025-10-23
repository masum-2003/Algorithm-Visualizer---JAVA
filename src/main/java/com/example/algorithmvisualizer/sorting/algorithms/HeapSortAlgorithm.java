package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

/**
 * Implementation of Heap Sort algorithm
 */
public class HeapSortAlgorithm extends SortingAlgorithm {
    private int heapSize;
    private int currentIndex;
    private boolean isHeapifying;
    private boolean isExtracting;
    private int extractionPhase = 0;
    private int heapifyIndex;
    private int heapifyPhase = 0;
    private int largest;
    private int left;
    private int right;
    
    public HeapSortAlgorithm(ArrayModel arrayModel) {
        super(arrayModel);
    }
    
    @Override
    public void initialize() {
        arrayModel.reset();
        heapSize = arrayModel.getSize();
        currentIndex = arrayModel.getSize() / 2 - 1;
        isHeapifying = true;
        isExtracting = false;
        heapifyPhase = 0;
        extractionPhase = 0;
        
        isInitialized = true;
        isRunning = true;
    }
    
    @Override
    public boolean step() {
        if (!isRunning) {
            return false;
        }
        
        // Building the max heap
        if (isHeapifying) {
            if (currentIndex >= 0) {
                // Starting a new heapify operation
                if (heapifyPhase == 0) {
                    heapifyIndex = currentIndex;
                    heapifyPhase = 1;
                    largest = heapifyIndex;
                    
                    // Highlight the root of the subtree
                    arrayModel.highlight(heapifyIndex);
                    
                    notifyStepCallbacks(createStep(
                        "Heapifying subtree rooted at index " + heapifyIndex
                    ));
                    
                    return true;
                }
                
                // Process the heapify
                return stepHeapify();
            } else {
                // Done building the heap, now start extracting
                isHeapifying = false;
                isExtracting = true;
                currentIndex = heapSize - 1;
                
                notifyStepCallbacks(createStep(
                    "Max heap built successfully. Starting extraction phase."
                ));
                
                return true;
            }
        }
        
        // Extracting elements from the heap
        if (isExtracting) {
            if (currentIndex > 0) {
                // Start a new extraction
                if (extractionPhase == 0) {
                    // Highlight the root and the element to swap with
                    arrayModel.highlight(0, currentIndex);
                    
                    notifyStepCallbacks(createStep(
                        "Swapping the root (largest element: " + arrayModel.get(0) + 
                        ") with the last element in the heap (" + arrayModel.get(currentIndex) + ")"
                    ));
                    
                    extractionPhase = 1;
                    return true;
                }
                
                // Swap the root (max element) with the last element in the heap
                if (extractionPhase == 1) {
                    arrayModel.swap(0, currentIndex);
                    
                    // Mark the last position as sorted
                    arrayModel.markSorted(currentIndex);
                    
                    // Reduce heap size
                    heapSize--;
                    
                    notifyStepCallbacks(createStep(
                        "Element " + arrayModel.get(currentIndex) + 
                        " is now in its correct sorted position " + currentIndex
                    ));
                    
                    extractionPhase = 2;
                    return true;
                }
                
                // Heapify the reduced heap
                if (extractionPhase == 2) {
                    // Start heapify operation on the root
                    heapifyIndex = 0;
                    heapifyPhase = 1;
                    largest = heapifyIndex;
                    
                    // Highlight the root of the heap
                    arrayModel.highlight(heapifyIndex);
                    
                    notifyStepCallbacks(createStep(
                        "Heapifying the reduced heap starting from the root"
                    ));
                    
                    extractionPhase = 3;
                    return true;
                }
                
                // Continue heapify
                if (extractionPhase == 3) {
                    boolean continueHeapify = stepHeapify();
                    
                    if (!continueHeapify) {
                        // Done with this heapify, move to the next extraction
                        currentIndex--;
                        extractionPhase = 0;
                    }
                    
                    return true;
                }
            } else {
                // Mark the last element as sorted
                arrayModel.markSorted(0);
                
                // Algorithm complete
                isRunning = false;
                
                notifyStepCallbacks(createStep("Heap Sort complete."));
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Perform one step of the heapify operation
     * @return true if there are more steps in the current heapify, false if done
     */
    private boolean stepHeapify() {
        // Calculate indices
        if (heapifyPhase == 1) {
            left = 2 * heapifyIndex + 1;
            right = 2 * heapifyIndex + 2;
            largest = heapifyIndex;
            
            // Highlight current node and its children (if they exist)
            arrayModel.highlight(heapifyIndex);
            if (left < heapSize) {
                arrayModel.highlight(left);
            }
            if (right < heapSize) {
                arrayModel.highlight(right);
            }
            
            notifyStepCallbacks(createStep(
                "Checking children of node at index " + heapifyIndex
            ));
            
            heapifyPhase = 2;
            return true;
        }
        
        // Compare with left child
        if (heapifyPhase == 2) {
            if (left < heapSize) {
                // Highlight current largest and left child
                arrayModel.highlight(largest, left);
                
                int compareResult = arrayModel.compare(left, largest);
                
                notifyStepCallbacks(createStep(
                    "Comparing left child (" + arrayModel.get(left) + 
                    ") with current largest (" + arrayModel.get(largest) + ")"
                ));
                
                if (compareResult > 0) {
                    largest = left;
                    
                    notifyStepCallbacks(createStep(
                        "Left child is larger, updating largest to index " + largest
                    ));
                } else {
                    notifyStepCallbacks(createStep(
                        "Left child is not larger"
                    ));
                }
            } else {
                notifyStepCallbacks(createStep(
                    "No left child exists"
                ));
            }
            
            heapifyPhase = 3;
            return true;
        }
        
        // Compare with right child
        if (heapifyPhase == 3) {
            if (right < heapSize) {
                // Highlight current largest and right child
                arrayModel.highlight(largest, right);
                
                int compareResult = arrayModel.compare(right, largest);
                
                notifyStepCallbacks(createStep(
                    "Comparing right child (" + arrayModel.get(right) + 
                    ") with current largest (" + arrayModel.get(largest) + ")"
                ));
                
                if (compareResult > 0) {
                    largest = right;
                    
                    notifyStepCallbacks(createStep(
                        "Right child is larger, updating largest to index " + largest
                    ));
                } else {
                    notifyStepCallbacks(createStep(
                        "Right child is not larger"
                    ));
                }
            } else {
                notifyStepCallbacks(createStep(
                    "No right child exists"
                ));
            }
            
            heapifyPhase = 4;
            return true;
        }
        
        // Check if we need to swap
        if (heapifyPhase == 4) {
            if (largest != heapifyIndex) {
                // Highlight nodes to swap
                arrayModel.highlight(heapifyIndex, largest);
                
                notifyStepCallbacks(createStep(
                    "Largest value found at index " + largest + 
                    ". Swapping with node at index " + heapifyIndex
                ));
                
                heapifyPhase = 5;
                return true;
            } else {
                notifyStepCallbacks(createStep(
                    "Heap property satisfied for this subtree"
                ));
                
                // If we're in the initial heapify phase, move to the next subtree
                if (isHeapifying) {
                    currentIndex--;
                }
                
                // Reset heapify phases
                heapifyPhase = 0;
                return false;
            }
        }
        
        // Perform the swap
        if (heapifyPhase == 5) {
            arrayModel.swap(heapifyIndex, largest);
            
            notifyStepCallbacks(createStep(
                "Swapped nodes at indices " + heapifyIndex + " and " + largest
            ));
            
            // Continue heapifying from the new position
            heapifyIndex = largest;
            heapifyPhase = 1;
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