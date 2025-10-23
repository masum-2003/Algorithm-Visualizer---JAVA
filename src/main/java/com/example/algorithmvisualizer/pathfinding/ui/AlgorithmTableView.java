package com.example.algorithmvisualizer.pathfinding.ui;

import com.example.algorithmvisualizer.pathfinding.algorithms.AStarAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.BFSAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.DFSAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.DijkstraAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.GreedyBestFirstAlgorithm;
import com.example.algorithmvisualizer.pathfinding.algorithms.PathfindingAlgorithm;
import com.example.algorithmvisualizer.pathfinding.model.Graph;
import com.example.algorithmvisualizer.pathfinding.model.Vertex;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Collection;
import java.util.Map;

/**
 * UI component to display algorithm steps and vertex distances in a table
 */
public class AlgorithmTableView extends VBox {
    private final Graph graph;
    private TableView<VertexData> table;
    private TextArea descriptionArea;
    
    public AlgorithmTableView(Graph graph) {
        this.graph = graph;
        setSpacing(15);
        setPadding(new Insets(5, 0, 10, 0));
        
        createDescriptionArea();
        createTableView();
    }
    
    private void createDescriptionArea() {
        // Section header
        Label descLabel = new Label("Algorithm Steps");
        descLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        descLabel.setPadding(new Insets(0, 0, 8, 0));
        descLabel.getStyleClass().add("section-label");
        
        // Description text area
        descriptionArea = new TextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setPrefHeight(120);
        descriptionArea.setWrapText(true);
        descriptionArea.setFont(Font.font("Consolas", 13));
        descriptionArea.getStyleClass().add("algorithm-description");
        
        VBox.setVgrow(descriptionArea, Priority.NEVER);
        getChildren().addAll(descLabel, descriptionArea);
    }
    
    private void createTableView() {
        // Section header
        Label tableLabel = new Label("Vertex Data");
        tableLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        tableLabel.setPadding(new Insets(12, 0, 8, 0));
        tableLabel.getStyleClass().add("section-label");
        
        // Create table
        table = new TableView<>();
        table.setPlaceholder(new Label("No data available"));
        table.setPrefHeight(200);
        table.getStyleClass().add("algorithm-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);  // Make columns fit available width
        
        // Vertex ID column
        TableColumn<VertexData, String> vertexColumn = new TableColumn<>("Vertex");
        vertexColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVertexId()));
        vertexColumn.setMaxWidth(1000);  // Allow to grow
        vertexColumn.setMinWidth(50);    // Minimum size
        vertexColumn.setPrefWidth(50);   // Default size
        vertexColumn.setStyle("-fx-alignment: CENTER;");
        
        // Distance column
        TableColumn<VertexData, String> distColumn = new TableColumn<>("Distance");
        distColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDistanceString()));
        distColumn.setMaxWidth(1000);
        distColumn.setMinWidth(60);
        distColumn.setPrefWidth(60);
        distColumn.setStyle("-fx-alignment: CENTER;");
        
        // F-Score column (for A*)
        TableColumn<VertexData, String> fScoreColumn = new TableColumn<>("F-Score");
        fScoreColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFScoreString()));
        fScoreColumn.setMaxWidth(1000);
        fScoreColumn.setMinWidth(60);
        fScoreColumn.setPrefWidth(60);
        fScoreColumn.setStyle("-fx-alignment: CENTER;");
        
        // Heuristic column (for A*)
        TableColumn<VertexData, String> heuristicColumn = new TableColumn<>("H");
        heuristicColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHeuristicString()));
        heuristicColumn.setMaxWidth(1000);
        heuristicColumn.setMinWidth(40);
        heuristicColumn.setPrefWidth(40);
        heuristicColumn.setStyle("-fx-alignment: CENTER;");
        
        // Status column
        TableColumn<VertexData, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatusString()));
        statusColumn.setMaxWidth(1000);
        statusColumn.setMinWidth(70);
        statusColumn.setPrefWidth(70);
        statusColumn.setStyle("-fx-alignment: CENTER;");
        
        // Add custom cell factory for status column to apply different styles
        statusColumn.setCellFactory(column -> new TableCell<VertexData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    
                    // Apply different styles based on status
                    switch (item) {
                        case "Start" -> {
                            setStyle("-fx-text-fill: #2f9e44; -fx-font-weight: bold;");
                            getStyleClass().add("status-start");
                        }
                        case "End" -> {
                            setStyle("-fx-text-fill: #e03131; -fx-font-weight: bold;");
                            getStyleClass().add("status-end");
                        }
                        case "Path" -> {
                            setStyle("-fx-text-fill: #f76707; -fx-font-weight: bold;");
                            getStyleClass().add("status-path");
                        }
                        case "Frontier" -> {
                            setStyle("-fx-text-fill: #f59f00; -fx-font-weight: bold;");
                            getStyleClass().add("status-frontier");
                        }
                        case "Visited" -> {
                            setStyle("-fx-text-fill: #1971c2;");
                            getStyleClass().add("status-visited");
                        }
                        default -> setStyle("");
                    }
                }
            }
        });
        
        // Add custom cell factory for vertex column to highlight vertices better
        vertexColumn.setCellFactory(column -> new TableCell<VertexData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                }
            }
        });
        
        // Custom cell factories for numeric columns
        distColumn.setCellFactory(this::createNumericCellFactory);
        fScoreColumn.setCellFactory(this::createNumericCellFactory);
        heuristicColumn.setCellFactory(this::createNumericCellFactory);
        
        // Add columns to table
        table.getColumns().addAll(vertexColumn, distColumn, fScoreColumn, heuristicColumn, statusColumn);
        
        // Set table selection mode
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        
        // Add hover effect
        table.setRowFactory(tv -> {
            TableRow<VertexData> row = new TableRow<>();
            row.setOnMouseEntered(event -> {
                if (!row.isEmpty()) {
                    row.setStyle("-fx-background-color: #f1f3f5;");
                }
            });
            row.setOnMouseExited(event -> {
                if (!row.isEmpty()) {
                    row.setStyle("");
                }
            });
            return row;
        });
        
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().addAll(tableLabel, table);
    }
    
    /**
     * Create a cell factory for numeric columns with styling
     */
    private TableCell<VertexData, String> createNumericCellFactory(TableColumn<VertexData, String> column) {
        return new TableCell<VertexData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    
                    if ("∞".equals(item)) {
                        setStyle("-fx-text-fill: #868e96; -fx-font-style: italic;");
                    } else {
                        setStyle("-fx-text-fill: #495057; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");
                    }
                }
            }
        };
    }
    
    /**
     * Update the table with current algorithm state
     */
    public void update(PathfindingAlgorithm algorithm, String description) {
        // Set the description with nicer formatting
        if (description != null) {
            descriptionArea.setText(description);
            descriptionArea.positionCaret(0);
        } else {
            descriptionArea.clear();
        }
        
        // Create the table data
        ObservableList<VertexData> data = FXCollections.observableArrayList();
        
        Collection<Vertex> vertices = graph.getVertices();
        Map<String, Double> distanceMap = null;
        Map<String, Double> fScoreMap = null;
        Map<String, Double> gScoreMap = null;
        Map<String, Double> heuristicMap = null;
        
        // Get the distance maps based on algorithm type
        if (algorithm instanceof DijkstraAlgorithm) {
            distanceMap = ((DijkstraAlgorithm) algorithm).getDistanceMap();
        } else if (algorithm instanceof AStarAlgorithm) {
            fScoreMap = ((AStarAlgorithm) algorithm).getFScoreMap();
            gScoreMap = ((AStarAlgorithm) algorithm).getGScoreMap();
        } else if (algorithm instanceof GreedyBestFirstAlgorithm) {
            heuristicMap = ((GreedyBestFirstAlgorithm) algorithm).getHeuristicMap();
        }
        
        // Build the table data
        for (Vertex vertex : vertices) {
            String vertexId = vertex.getId();
            
            double distance = Double.POSITIVE_INFINITY;
            double fScore = Double.POSITIVE_INFINITY;
            double hScore = 0;
            
            if (distanceMap != null && distanceMap.containsKey(vertexId)) {
                distance = distanceMap.get(vertexId);
            } else if (gScoreMap != null && gScoreMap.containsKey(vertexId)) {
                distance = gScoreMap.get(vertexId);
            }
            
            if (fScoreMap != null && fScoreMap.containsKey(vertexId)) {
                fScore = fScoreMap.get(vertexId);
                if (distance != Double.POSITIVE_INFINITY) {
                    hScore = fScore - distance;
                }
            } else if (heuristicMap != null && heuristicMap.containsKey(vertexId)) {
                hScore = heuristicMap.get(vertexId);
            }
            
            String status = getVertexStatus(vertex);
            
            data.add(new VertexData(vertexId, distance, fScore, hScore, status));
        }
        
        table.setItems(data);
        
        // Scroll to the processed vertex if possible
        table.getItems().stream()
            .filter(item -> "Visited".equals(item.getStatusString()) || "Frontier".equals(item.getStatusString()))
            .findFirst()
            .ifPresent(item -> table.scrollTo(item));
    }
    
    private String getVertexStatus(Vertex vertex) {
        if (vertex.isStart()) {
            return "Start";
        } else if (vertex.isEnd()) {
            return "End";
        } else if (vertex.isPath()) {
            return "Path";
        } else if (vertex.isFrontier()) {
            return "Frontier";
        } else if (vertex.isVisited()) {
            return "Visited";
        } else {
            return "Unvisited";
        }
    }
    
    /**
     * Helper class to hold vertex data for the table
     */
    private static class VertexData {
        private final String vertexId;
        private final double distance;
        private final double fScore;
        private final double heuristic;
        private final String status;
        
        public VertexData(String vertexId, double distance, double fScore, double heuristic, String status) {
            this.vertexId = vertexId;
            this.distance = distance;
            this.fScore = fScore;
            this.heuristic = heuristic;
            this.status = status;
        }
        
        public String getVertexId() {
            return vertexId;
        }
        
        public String getDistanceString() {
            return formatValue(distance);
        }
        
        public String getFScoreString() {
            return formatValue(fScore);
        }
        
        public String getHeuristicString() {
            return formatValue(heuristic);
        }
        
        public String getStatusString() {
            return status;
        }
        
        private String formatValue(double value) {
            if (value == Double.POSITIVE_INFINITY) {
                return "∞";
            } else {
                return String.format("%.1f", value);
            }
        }
    }
} 