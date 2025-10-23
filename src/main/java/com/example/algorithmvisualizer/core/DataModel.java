package com.example.algorithmvisualizer.core;

/**
 * Base interface for data models used by visualization algorithms.
 */
public interface DataModel {
    /**
     * Creates a deep copy of the model for reset operations.
     */
    DataModel copy();
} 