package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Implementation of Quick Sort algorithm
 * Time Complexity: O(n log n) average case, O(n²) worst case
 * Space Complexity: O(log n) for the recursive call stack
 */
public class QuickSortAlgorithm extends SortingAlgorithm {
    private Deque<int[]> stack;
    private int[] currentRange;
    private int pivotIndex;
    private int left;
    private int right;
    private State state;
    
    private enum State {
        SELECT_RANGE, PARTITION, DONE
    }
    
    public QuickSortAlgorithm(ArrayModel arrayModel) {
        super(arrayModel);
    }
    
    @Override
    public void initialize() {
        if (isInitialized) {
            reset();
        }
        
        stack = new ArrayDeque<>();
        stack.push(new int[]{0, arrayModel.getSize() - 1});
        state = State.SELECT_RANGE;
        isInitialized = true;
        
        notifyStepCallbacks(new AlgorithmStep(
            arrayModel.getArray(),
            new int[]{},
            new int[]{},
            "Starting Quick Sort. Will partition the array and recursively sort subarrays.",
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
        
        // Check if we're done
        if (stack.isEmpty() && state == State.SELECT_RANGE) {
            arrayModel.markAllSorted();
            
            notifyStepCallbacks(new AlgorithmStep(
                arrayModel.getArray(),
                new int[]{},
                createRangeArray(0, arrayModel.getSize() - 1),
                "Array is sorted! Quick Sort complete. Performed " + 
                arrayModel.getComparisons() + " comparisons and " + 
                arrayModel.getSwaps() + " swaps.",
                arrayModel.getComparisons(),
                arrayModel.getSwaps()
            ));
            
            state = State.DONE;
            isRunning = false;
            return false;
        }
        
        if (state == State.SELECT_RANGE) {
            // Get next range to process
            currentRange = stack.pop();
            int start = currentRange[0];
            int end = currentRange[1];
            
            // If range has 0 or 1 elements, it's already sorted
            if (start >= end) {
                if (start == end) {
                    arrayModel.markSorted(start);
                }
                
                notifyStepCallbacks(new AlgorithmStep(
                    arrayModel.getArray(),
                    new int[]{start},
                    getSortedIndices(),
                    "Subarray [" + start + " to " + end + "] has 0 or 1 elements and is already sorted.",
                    arrayModel.getComparisons(),
                    arrayModel.getSwaps()
                ));
                
                return true;
            }
            
            // Select pivot (rightmost element)
            pivotIndex = end;
            left = start;
            right = end - 1;
            
            notifyStepCallbacks(new AlgorithmStep(
                arrayModel.getArray(),
                new int[]{pivotIndex},
                getSortedIndices(),
                "Selected pivot: " + arrayModel.get(pivotIndex) + 
                " at position " + pivotIndex + ". Will now partition subarray [" + 
                start + " to " + end + "].",
                arrayModel.getComparisons(),
                arrayModel.getSwaps()
            ));
            
            state = State.PARTITION;
            return true;
        }
        
        if (state == State.PARTITION) {
            // If partitioning is complete
            if (left > right) {
                // Place pivot in its final position
                arrayModel.swap(left, pivotIndex);
                pivotIndex = left;
                
                // Mark pivot as sorted
                arrayModel.markSorted(pivotIndex);
                
                notifyStepCallbacks(new AlgorithmStep(
                    arrayModel.getArray(),
                    new int[]{pivotIndex},
                    getSortedIndices(),
                    "Pivot " + arrayModel.get(pivotIndex) + 
                    " is now in its final sorted position at index " + pivotIndex + ".",
                    arrayModel.getComparisons(),
                    arrayModel.getSwaps()
                ));
                
                // Add subarrays to stack (right first, then left)
                int start = currentRange[0];
                int end = currentRange[1];
                
                if (pivotIndex + 1 < end) {
                    stack.push(new int[]{pivotIndex + 1, end});
                }
                
                if (start < pivotIndex - 1) {
                    stack.push(new int[]{start, pivotIndex - 1});
                }
                
                StringBuilder description = new StringBuilder();
                description.append("Adding subarrays to process: ");
                if (pivotIndex + 1 < end) {
                    description.append("[").append(pivotIndex + 1).append(" to ")
                              .append(end).append("] ");
                }
                if (start < pivotIndex - 1) {
                    description.append("[").append(start).append(" to ")
                              .append(pivotIndex - 1).append("]");
                }
                if (pivotIndex + 1 >= end && start >= pivotIndex - 1) {
                    description.append("None (both subarrays are trivially sorted)");
                }
                
                notifyStepCallbacks(new AlgorithmStep(
                    arrayModel.getArray(),
                    new int[]{},
                    getSortedIndices(),
                    description.toString(),
                    arrayModel.getComparisons(),
                    arrayModel.getSwaps()
                ));
                
                state = State.SELECT_RANGE;
                return true;
            }
            
            // Compare current element with pivot
            arrayModel.highlight(left, pivotIndex);
            int compareResult = arrayModel.compare(left, pivotIndex);
            
            StringBuilder description = new StringBuilder();
            description.append("Comparing element at position ").append(left)
                      .append(" (").append(arrayModel.get(left)).append(") with pivot ")
                      .append(arrayModel.get(pivotIndex)).append(". ");
            
            if (compareResult <= 0) {
                // Element is less than or equal to pivot, move left pointer
                description.append("Element is less than or equal to pivot, moving left pointer.");
                left++;
            } else {
                // Element is greater than pivot, find element from right to swap
                boolean found = false;
                
                while (right >= left) {
                    arrayModel.highlight(right, pivotIndex);
                    int rightCompare = arrayModel.compare(right, pivotIndex);
                    
                    description.append("Element at position ").append(right)
                              .append(" (").append(arrayModel.get(right)).append(") ");
                    
                    if (rightCompare <= 0) {
                        // Found element to swap
                        arrayModel.swap(left, right);
                        
                        description.append("is less than or equal to pivot, swapping with position ")
                                  .append(left).append(".");
                        
                        found = true;
                        left++;
                        right--;
                        break;
                    } else {
                        description.append("is greater than pivot, moving right pointer. ");
                        right--;
                    }
                }
                
                if (!found) {
                    description.append("No suitable element found to swap.");
                }
            }
            
            notifyStepCallbacks(new AlgorithmStep(
                arrayModel.getArray(),
                new int[]{left, right, pivotIndex},
                getSortedIndices(),
                description.toString(),
                arrayModel.getComparisons(),
                arrayModel.getSwaps()
            ));
            
            return true;
        }
        
        return false;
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
        stack = null;
        currentRange = null;
        state = null;
    }
    
    /**
     * Get the indices of all elements that are already in their final sorted positions
     */
    private int[] getSortedIndices() {
        int size = arrayModel.getSize();
        int count = 0;
        
        // Count sorted elements
        for (int i = 0; i < size; i++) {
            if (arrayModel.isSorted(i)) {
                count++;
            }
        }
        
        // Create array of sorted indices
        int[] sortedIndices = new int[count];
        int index = 0;
        for (int i = 0; i < size; i++) {
            if (arrayModel.isSorted(i)) {
                sortedIndices[index++] = i;
            }
        }
        
        return sortedIndices;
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