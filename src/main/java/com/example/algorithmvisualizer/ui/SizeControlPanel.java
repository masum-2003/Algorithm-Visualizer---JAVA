package com.example.algorithmvisualizer.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Control panel for adjusting the array and graph sizes.
 */
public class SizeControlPanel extends HBox {
    
    private Slider arraySizeSlider;
    private TextField arraySizeField;
    
    private int arraySize = 25;
    // We still maintain these values internally but don't show controls
    private int gridRows = 10;
    private int gridCols = 15;
    
    private SizeChangeListener sizeChangeListener;
    
    /**
     * Creates a new size control panel.
     */
    public SizeControlPanel() {
        this.setPadding(new Insets(5, 10, 5, 10));
        this.setSpacing(20);
        this.setAlignment(Pos.CENTER);
        this.getStyleClass().add("size-control-panel");
        
        // Array size controls
        GridPane arraySizeControls = new GridPane();
        arraySizeControls.setHgap(10);
        arraySizeControls.setVgap(5);
        arraySizeControls.getStyleClass().add("size-control-grid");
        
        Label arraySizeLabel = new Label("Elements Count:");
        arraySizeSlider = new Slider(10, 100, arraySize);
        arraySizeSlider.setShowTickMarks(true);
        arraySizeSlider.setShowTickLabels(true);
        arraySizeSlider.setMajorTickUnit(20);
        arraySizeSlider.setBlockIncrement(5);
        arraySizeSlider.setPrefWidth(300);
        
        arraySizeField = new TextField(String.valueOf(arraySize));
        arraySizeField.setPrefWidth(50);
        
        // Add array size controls to grid
        arraySizeControls.add(arraySizeLabel, 0, 0, 2, 1);
        arraySizeControls.add(arraySizeSlider, 0, 1);
        arraySizeControls.add(arraySizeField, 1, 1);
        
        // Add all components to the panel
        this.getChildren().add(arraySizeControls);
        
        // Setup event handlers
        setupEventHandlers();
    }
    
    private void setupEventHandlers() {
        // Array size
        arraySizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int value = newVal.intValue();
            arraySizeField.setText(String.valueOf(value));
            arraySize = value;
            
            // Maintain aspect ratio for grid - set rows/cols based on array size
            // This ensures grid size scales with array size
            gridRows = Math.max(5, Math.min(20, value / 2));
            gridCols = (int)(gridRows * 1.5);
            
            notifySizeChanged();
        });
        
        arraySizeField.setOnAction(e -> {
            try {
                int value = Integer.parseInt(arraySizeField.getText());
                if (value >= 10 && value <= 100) {
                    arraySizeSlider.setValue(value);
                    arraySize = value;
                    
                    // Maintain aspect ratio for grid
                    gridRows = Math.max(5, Math.min(20, value / 2));
                    gridCols = (int)(gridRows * 1.5);
                    
                    notifySizeChanged();
                } else {
                    // Reset to current value if invalid
                    arraySizeField.setText(String.valueOf(arraySize));
                }
            } catch (NumberFormatException ex) {
                // Reset to current value if invalid
                arraySizeField.setText(String.valueOf(arraySize));
            }
        });
    }
    
    /**
     * Gets the current array size.
     */
    public int getArraySize() {
        return arraySize;
    }
    
    /**
     * Gets the current grid rows.
     */
    public int getGridRows() {
        return gridRows;
    }
    
    /**
     * Gets the current grid columns.
     */
    public int getGridCols() {
        return gridCols;
    }
    
    /**
     * Sets the size change listener.
     */
    public void setSizeChangeListener(SizeChangeListener listener) {
        this.sizeChangeListener = listener;
    }
    
    /**
     * Notifies the listener of size changes.
     */
    private void notifySizeChanged() {
        if (sizeChangeListener != null) {
            sizeChangeListener.onSizeChanged(arraySize, gridRows, gridCols);
        }
    }
    
    /**
     * Interface for size change listeners.
     */
    public interface SizeChangeListener {
        void onSizeChanged(int arraySize, int gridRows, int gridCols);
    }
} 