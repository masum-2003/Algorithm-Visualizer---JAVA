package com.example.algorithmvisualizer.pathfinding.model;

/**
 * Represents a node (cell) in the pathfinding grid
 */
public class Node {
    private final int row;
    private final int col;
    private boolean isWall;
    private boolean isVisited;
    private boolean isPath;
    private boolean isStart;
    private boolean isEnd;
    private boolean isFrontier;
    private double gScore; // Cost from start to current node
    private double fScore; // Estimated total cost from start to goal through this node
    private Node parent; // For path reconstruction

    public Node(int row, int col) {
        this.row = row;
        this.col = col;
        this.isWall = false;
        reset();
    }

    public void reset() {
        this.isVisited = false;
        this.isPath = false;
        this.isFrontier = false;
        this.gScore = Double.POSITIVE_INFINITY;
        this.fScore = Double.POSITIVE_INFINITY;
        this.parent = null;
    }

    public void resetPath() {
        this.isVisited = false;
        this.isPath = false;
        this.isFrontier = false;
    }

    // Getters and setters
    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isWall() {
        return isWall;
    }

    public void setWall(boolean wall) {
        isWall = wall;
    }

    public boolean isVisited() {
        return isVisited;
    }

    public void setVisited(boolean visited) {
        isVisited = visited;
    }

    public boolean isPath() {
        return isPath;
    }

    public void setPath(boolean path) {
        isPath = path;
    }
    
    public boolean isStart() {
        return isStart;
    }

    public void setStart(boolean start) {
        isStart = start;
    }

    public boolean isEnd() {
        return isEnd;
    }

    public void setEnd(boolean end) {
        isEnd = end;
    }
    
    public boolean isFrontier() {
        return isFrontier;
    }

    public void setFrontier(boolean frontier) {
        isFrontier = frontier;
    }

    public double getGScore() {
        return gScore;
    }

    public void setGScore(double gScore) {
        this.gScore = gScore;
    }

    public double getFScore() {
        return fScore;
    }

    public void setFScore(double fScore) {
        this.fScore = fScore;
    }

    public Node getParent() {
        return parent;
    }

    public void setParent(Node parent) {
        this.parent = parent;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Node)) return false;
        Node other = (Node) obj;
        return row == other.row && col == other.col;
    }
    
    @Override
    public int hashCode() {
        return 31 * row + col;
    }
} 