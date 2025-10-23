package com.example.algorithmvisualizer.sorting.algorithms;

import com.example.algorithmvisualizer.sorting.model.ArrayModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Implementation of Merge Sort algorithm
 */
public class MergeSortAlgorithm extends SortingAlgorithm {
    // To track the state of the algorithm
    private static class MergeTask {
        int left;
        int right;
        int mid;
        int current;
        int leftPtr;
        int rightPtr;
        int[] tempArray;
        boolean isSplitting;
        boolean isMerging;
        boolean isLeftDone;
        boolean isRightDone;
        boolean isCopying;
        int copyIndex;
        
        MergeTask(int left, int right) {
            this.left = left;
            this.right = right;
            this.isSplitting = true;
            this.isMerging = false;
            this.isCopying = false;
        }
    }
    
    private final Queue<MergeTask> taskQueue = new LinkedList<>();
    private MergeTask currentTask = null;
    private final List<int[]> mergedRanges = new ArrayList<>();
    
    public MergeSortAlgorithm(ArrayModel arrayModel) {
        super(arrayModel);
    }
    
    @Override
    public void initialize() {
        arrayModel.reset();
        taskQueue.clear();
        mergedRanges.clear();
        
        // Start with the whole array
        taskQueue.add(new MergeTask(0, arrayModel.getSize() - 1));
        
        isInitialized = true;
        isRunning = true;
    }
    
    @Override
    public boolean step() {
        if (!isRunning) {
            return false;
        }
        
        // If no current task, get the next task from the queue
        if (currentTask == null) {
            if (taskQueue.isEmpty()) {
                // All tasks completed
                arrayModel.markAllSorted();
                isRunning = false;
                
                notifyStepCallbacks(createStep("Merge Sort complete."));
                return false;
            }
            
            currentTask = taskQueue.poll();
        }
        
        // Process splitting phase
        if (currentTask.isSplitting) {
            if (currentTask.left < currentTask.right) {
                // Calculate the middle point
                currentTask.mid = currentTask.left + (currentTask.right - currentTask.left) / 2;
                
                // Highlight the range we're working on
                for (int i = currentTask.left; i <= currentTask.right; i++) {
                    arrayModel.highlight(i);
                }
                
                notifyStepCallbacks(createStep("Splitting array from index " + 
                    currentTask.left + " to " + currentTask.right + 
                    " (middle at " + currentTask.mid + ")"));
                
                // Queue the split tasks in reverse order (so the left side is processed first)
                taskQueue.add(new MergeTask(currentTask.mid + 1, currentTask.right)); // Right half
                taskQueue.add(new MergeTask(currentTask.left, currentTask.mid)); // Left half
                
                // Move to merging phase
                currentTask.isSplitting = false;
                currentTask.isMerging = true;
                
                // Prepare for merging
                currentTask.leftPtr = currentTask.left;
                currentTask.rightPtr = currentTask.mid + 1;
                currentTask.current = currentTask.left;
                currentTask.tempArray = new int[currentTask.right - currentTask.left + 1];
                currentTask.isLeftDone = false;
                currentTask.isRightDone = false;
                
                return true;
            } else {
                // Single element - already sorted
                arrayModel.markSorted(currentTask.left);
                
                notifyStepCallbacks(createStep(
                    "Single element at index " + currentTask.left + 
                    " is already sorted"
                ));
                
                // Done with this task
                currentTask = null;
                return true;
            }
        }
        
        // Check if we need to wait for sub-tasks to complete
        boolean leftRangeMerged = isMerged(currentTask.left, currentTask.mid);
        boolean rightRangeMerged = isMerged(currentTask.mid + 1, currentTask.right);
        
        if (currentTask.isMerging && (!leftRangeMerged || !rightRangeMerged)) {
            notifyStepCallbacks(createStep(
                "Waiting for sub-ranges to be processed"
            ));
            
            // Pop this task and put it back at the end of the queue
            taskQueue.add(currentTask);
            currentTask = null;
            return true;
        }
        
        // Process merging phase
        if (currentTask.isMerging) {
            currentTask.isLeftDone = currentTask.leftPtr > currentTask.mid;
            currentTask.isRightDone = currentTask.rightPtr > currentTask.right;
            
            // If not done merging, continue
            if (!currentTask.isLeftDone || !currentTask.isRightDone) {
                int targetIndex = currentTask.current - currentTask.left;
                
                // Highlight elements being compared
                if (!currentTask.isLeftDone && !currentTask.isRightDone) {
                    arrayModel.highlight(currentTask.leftPtr, currentTask.rightPtr);
                    
                    // Compare and merge
                    int comparisonResult = arrayModel.compare(currentTask.leftPtr, currentTask.rightPtr);
                    
                    notifyStepCallbacks(createStep(
                        "Comparing elements at positions " + currentTask.leftPtr + 
                        " (" + arrayModel.get(currentTask.leftPtr) + ") and " + 
                        currentTask.rightPtr + " (" + arrayModel.get(currentTask.rightPtr) + ")"
                    ));
                    
                    if (comparisonResult <= 0) {
                        // Left element is smaller or equal
                        currentTask.tempArray[targetIndex] = arrayModel.get(currentTask.leftPtr);
                        currentTask.leftPtr++;
                        
                        notifyStepCallbacks(createStep(
                            "Taking element from left side: " + 
                            currentTask.tempArray[targetIndex]
                        ));
                    } else {
                        // Right element is smaller
                        currentTask.tempArray[targetIndex] = arrayModel.get(currentTask.rightPtr);
                        currentTask.rightPtr++;
                        
                        notifyStepCallbacks(createStep(
                            "Taking element from right side: " + 
                            currentTask.tempArray[targetIndex]
                        ));
                    }
                } else if (!currentTask.isLeftDone) {
                    // Take from left side
                    arrayModel.highlight(currentTask.leftPtr);
                    currentTask.tempArray[targetIndex] = arrayModel.get(currentTask.leftPtr);
                    currentTask.leftPtr++;
                    
                    notifyStepCallbacks(createStep(
                        "Taking remaining element from left side: " + 
                        currentTask.tempArray[targetIndex]
                    ));
                } else {
                    // Take from right side
                    arrayModel.highlight(currentTask.rightPtr);
                    currentTask.tempArray[targetIndex] = arrayModel.get(currentTask.rightPtr);
                    currentTask.rightPtr++;
                    
                    notifyStepCallbacks(createStep(
                        "Taking remaining element from right side: " + 
                        currentTask.tempArray[targetIndex]
                    ));
                }
                
                currentTask.current++;
                return true;
            } else {
                // Done merging, prepare to copy back to original array
                currentTask.isMerging = false;
                currentTask.isCopying = true;
                currentTask.copyIndex = 0;
                
                notifyStepCallbacks(createStep(
                    "Merging complete, copying back to original array"
                ));
                
                return true;
            }
        }
        
        // Process copying phase
        if (currentTask.isCopying) {
            if (currentTask.copyIndex < currentTask.tempArray.length) {
                int targetPosition = currentTask.left + currentTask.copyIndex;
                int value = currentTask.tempArray[currentTask.copyIndex];
                
                // Set the value directly (not a swap)
                arrayModel.set(targetPosition, value);
                
                // Highlight the element being copied
                arrayModel.highlight(targetPosition);
                
                notifyStepCallbacks(createStep(
                    "Copying sorted element " + value + 
                    " to position " + targetPosition
                ));
                
                currentTask.copyIndex++;
                return true;
            } else {
                // All elements copied back, mark this range as merged
                mergedRanges.add(new int[]{currentTask.left, currentTask.right});
                
                // Mark all elements in this range as sorted
                for (int i = currentTask.left; i <= currentTask.right; i++) {
                    arrayModel.markSorted(i);
                }
                
                notifyStepCallbacks(createStep(
                    "Range from " + currentTask.left + 
                    " to " + currentTask.right + " is now sorted"
                ));
                
                // Done with this task
                currentTask = null;
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if a range has been previously merged
     */
    private boolean isMerged(int left, int right) {
        // Base case: a single element is considered merged
        if (left == right) return true;
        
        // Check the merged ranges list
        for (int[] range : mergedRanges) {
            if (range[0] <= left && range[1] >= right) {
                return true;
            }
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