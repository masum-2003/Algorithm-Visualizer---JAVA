package com.example.algorithmvisualizer.pathfinding.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a grid for pathfinding algorithms
 */
public class Grid {
    private final int rows;
    private final int cols;
    private final Node[][] nodes;
    private Node startNode;
    private Node endNode;

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.nodes = new Node[rows][cols];
        
        // Initialize all nodes
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                nodes[row][col] = new Node(row, col);
            }
        }
    }

    public void reset() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                nodes[row][col].reset();
            }
        }
    }

    public void resetPath() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                nodes[row][col].resetPath();
            }
        }
    }

    public List<Node> getNeighbors(Node node) {
        List<Node> neighbors = new ArrayList<>();
        int row = node.getRow();
        int col = node.getCol();

        // Check all 4 possible neighbors (no diagonals)
        int[][] directions = {
            {-1, 0}, // up
            {1, 0},  // down
            {0, -1}, // left
            {0, 1}   // right
        };

        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            
            // Check if within bounds
            if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols) {
                Node neighbor = nodes[newRow][newCol];
                // Only add walkable nodes
                if (!neighbor.isWall()) {
                    neighbors.add(neighbor);
                }
            }
        }

        return neighbors;
    }

    public Node getNode(int row, int col) {
        if (row >= 0 && row < rows && col >= 0 && col < cols) {
            return nodes[row][col];
        }
        return null;
    }

    public void setStartNode(int row, int col) {
        if (startNode != null) {
            startNode.setStart(false);
        }
        startNode = getNode(row, col);
        if (startNode != null) {
            startNode.setStart(true);
            startNode.setWall(false);
            if (startNode == endNode) {
                endNode = null;
            }
        }
    }

    public void setEndNode(int row, int col) {
        if (endNode != null) {
            endNode.setEnd(false);
        }
        endNode = getNode(row, col);
        if (endNode != null) {
            endNode.setEnd(true);
            endNode.setWall(false);
            if (endNode == startNode) {
                startNode = null;
            }
        }
    }

    public void toggleWall(int row, int col) {
        Node node = getNode(row, col);
        if (node != null && !node.isStart() && !node.isEnd()) {
            node.setWall(!node.isWall());
        }
    }

    public void clearWalls() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                nodes[row][col].setWall(false);
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Node getStartNode() {
        return startNode;
    }

    public Node getEndNode() {
        return endNode;
    }
} 