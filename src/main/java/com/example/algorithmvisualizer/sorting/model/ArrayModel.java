package com.example.algorithmvisualizer.sorting.model;

import java.util.Arrays;
import java.util.Random;

/**
 * Model representing an array for sorting algorithms
 */
public class ArrayModel {
    private int[] array;
    private int[] originalArray;
    private int comparisons;
    private int swaps;
    private boolean[] highlighted;
    private boolean[] sorted;
    
    /**
     * Create a model with a random array of integers
     */
    public ArrayModel(int size) {
        this.array = new int[size];
        this.highlighted = new boolean[size];
        this.sorted = new boolean[size];
        
        generateRandomArray(size, 1, 100);
        resetStatistics();
    }
    
    /**
     * Create a model with a predefined array
     */
    public ArrayModel(int[] array) {
        this.array = Arrays.copyOf(array, array.length);
        this.highlighted = new boolean[array.length];
        this.sorted = new boolean[array.length];
        saveOriginalArray();
        resetStatistics();
    }
    
    /**
     * Generate a random array
     */
    public void generateRandomArray(int size, int min, int max) {
        array = new int[size];
        highlighted = new boolean[size];
        sorted = new boolean[size];
        
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(max - min + 1) + min;
        }
        
        saveOriginalArray();
        resetStatistics();
    }
    
    /**
     * Save the current array as the original array
     */
    private void saveOriginalArray() {
        originalArray = Arrays.copyOf(array, array.length);
    }
    
    /**
     * Reset the array to its original state
     */
    public void reset() {
        if (originalArray != null) {
            array = Arrays.copyOf(originalArray, originalArray.length);
        }
        
        clearHighlights();
        clearSorted();
        resetStatistics();
    }
    
    /**
     * Reset comparison and swap counts
     */
    public void resetStatistics() {
        comparisons = 0;
        swaps = 0;
    }
    
    /**
     * Clear all highlights
     */
    public void clearHighlights() {
        Arrays.fill(highlighted, false);
    }
    
    /**
     * Clear all sorted flags
     */
    public void clearSorted() {
        Arrays.fill(sorted, false);
    }
    
    /**
     * Highlight specified indices
     */
    public void highlight(int... indices) {
        clearHighlights();
        for (int index : indices) {
            if (index >= 0 && index < array.length) {
                highlighted[index] = true;
            }
        }
    }
    
    /**
     * Mark indices as sorted
     */
    public void markSorted(int... indices) {
        for (int index : indices) {
            if (index >= 0 && index < array.length) {
                sorted[index] = true;
            }
        }
    }
    
    /**
     * Mark all elements as sorted
     */
    public void markAllSorted() {
        Arrays.fill(sorted, true);
    }
    
    /**
     * Get the value at the specified index
     */
    public int get(int index) {
        if (index < 0 || index >= array.length) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        return array[index];
    }
    
    /**
     * Set a value at the specified index
     */
    public void set(int index, int value) {
        if (index < 0 || index >= array.length) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        array[index] = value;
    }
    
    /**
     * Swap elements at two indices and increment the swap counter
     */
    public void swap(int i, int j) {
        if (i < 0 || i >= array.length || j < 0 || j >= array.length) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + i + " or " + j);
        }
        
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
        swaps++;
    }
    
    /**
     * Compare elements at two indices and increment the comparison counter
     */
    public int compare(int i, int j) {
        if (i < 0 || i >= array.length || j < 0 || j >= array.length) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + i + " or " + j);
        }
        
        comparisons++;
        return Integer.compare(array[i], array[j]);
    }
    
    /**
     * Check if the array is fully sorted
     */
    public boolean isSorted() {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] > array[i + 1]) {
                return false;
            }
        }
        return true;
    }
    
    // Getter methods
    
    public int[] getArray() {
        return Arrays.copyOf(array, array.length);
    }
    
    public int getSize() {
        return array.length;
    }
    
    public int getComparisons() {
        return comparisons;
    }
    
    public int getSwaps() {
        return swaps;
    }
    
    public boolean isHighlighted(int index) {
        return index >= 0 && index < highlighted.length && highlighted[index];
    }
    
    public boolean isSorted(int index) {
        return index >= 0 && index < sorted.length && sorted[index];
    }
} 