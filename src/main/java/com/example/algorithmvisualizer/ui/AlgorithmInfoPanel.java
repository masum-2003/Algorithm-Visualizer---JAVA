package com.example.algorithmvisualizer.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.control.TextArea;
import javafx.scene.control.Separator;

/**
 * Panel for displaying information about the current algorithm.
 */
public class AlgorithmInfoPanel extends VBox {
    
    private Label titleLabel;
    private Label descriptionLabel;
    private Label timeComplexityLabel;
    private Label spaceComplexityLabel;
    private TextArea pseudocodeArea;
    private Label statsLabel;
    
    /**
     * Creates a new algorithm info panel.
     */
    public AlgorithmInfoPanel() {
        this.setPadding(new Insets(10));
        this.setAlignment(Pos.TOP_CENTER);
        this.getStyleClass().add("algorithm-info-panel");
        
        // Create elements for info display
        titleLabel = new Label("Select an Algorithm");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #bd93f9;");
        titleLabel.setWrapText(true);
        
        descriptionLabel = new Label("Please select an algorithm to visualize.");
        descriptionLabel.setStyle("-fx-font-size: 12px;");
        descriptionLabel.setWrapText(true);
        
        // Complexity panel
        VBox complexityBox = new VBox(5);
        complexityBox.getStyleClass().add("complexity-box");
        complexityBox.setPadding(new Insets(8));
        
        Label complexityTitle = new Label("Complexity Analysis");
        complexityTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        
        timeComplexityLabel = new Label("Time: -");
        timeComplexityLabel.setStyle("-fx-font-size: 12px;");
        
        spaceComplexityLabel = new Label("Space: -");
        spaceComplexityLabel.setStyle("-fx-font-size: 12px;");
        
        complexityBox.getChildren().addAll(complexityTitle, timeComplexityLabel, spaceComplexityLabel);
        
        // Pseudocode panel
        VBox pseudocodeBox = new VBox(5);
        pseudocodeBox.getStyleClass().add("pseudocode-box");
        pseudocodeBox.setPadding(new Insets(8));
        
        Label pseudocodeTitle = new Label("Pseudocode");
        pseudocodeTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        
        pseudocodeArea = new TextArea();
        pseudocodeArea.setEditable(false);
        pseudocodeArea.setWrapText(true);
        pseudocodeArea.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 11px;");
        pseudocodeArea.setPrefHeight(200);
        
        pseudocodeBox.getChildren().addAll(pseudocodeTitle, pseudocodeArea);
        
        // Stats panel
        statsLabel = new Label("");
        statsLabel.setStyle("-fx-font-size: 12px;");
        statsLabel.setWrapText(true);
        
        // Add all components to the panel
        this.getChildren().addAll(
            titleLabel,
            new Separator(),
            descriptionLabel,
            new Separator(),
            complexityBox,
            pseudocodeBox,
            statsLabel
        );
        
        // Add spacing between elements
        VBox.setMargin(descriptionLabel, new Insets(5, 0, 5, 0));
        VBox.setMargin(complexityBox, new Insets(5, 0, 5, 0));
        VBox.setMargin(pseudocodeBox, new Insets(5, 0, 5, 0));
        VBox.setMargin(statsLabel, new Insets(5, 0, 0, 0));
    }
    
    /**
     * Updates the algorithm information displayed.
     */
    public void updateAlgorithmInfo(String name, String description, 
                                  String timeComplexity, String spaceComplexity,
                                  String pseudocode) {
        titleLabel.setText(name);
        descriptionLabel.setText(description);
        timeComplexityLabel.setText("Time: " + timeComplexity);
        spaceComplexityLabel.setText("Space: " + spaceComplexity);
        pseudocodeArea.setText(pseudocode);
    }
    
    /**
     * Updates the statistics display.
     */
    public void updateStatistics(String statistics) {
        statsLabel.setText(statistics);
    }
} 