package com.example.llamabench.ui.component;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.grid.Grid;

import java.util.*;

/**
 * Grid component for displaying benchmark results in a tabular format.
 */
public class BenchmarkGrid extends VerticalLayout {

    private final Grid<Map<String, Object>> grid = new Grid<>();
    private final List<Map<String, Object>> data = new ArrayList<>();

    public BenchmarkGrid() {
        initComponents();
        buildLayout();
    }

    private void initComponents() {
        grid.setWidthFull();
        grid.setHeight("400px");
        grid.setAllRowsVisible(false);
        grid.setSelectionMode(Grid.SelectionMode.NONE);
        grid.getElement().getStyle().set("border", "1px solid #e0e0e0")
                .set("border-radius", "8px").set("overflow", "hidden");

        // Configure columns
        grid.addColumn(row -> formatValue(row.get("model")))
                .setHeader("Model")
                .setKey("model")
                .setWidth("150px")
                .setSortable(true);

        grid.addColumn(row -> formatValue(row.get("quantization")))
                .setHeader("Quantization")
                .setKey("quantization")
                .setWidth("100px")
                .setSortable(true);

        grid.addColumn(row -> formatValue(row.get("context")))
                .setHeader("Context")
                .setKey("context")
                .setWidth("90px")
                .setSortable(true);

        grid.addColumn(row -> formatValue(row.get("batch")))
                .setHeader("Batch")
                .setKey("batch")
                .setWidth("80px")
                .setSortable(true);

        grid.addColumn(row -> formatValue(row.get("ubatch")))
                .setHeader("U-Batch")
                .setKey("ubatch")
                .setWidth("90px")
                .setSortable(true);

        grid.addColumn(row -> {
            Boolean fa = (Boolean) row.get("flashAttention");
            return fa != null && fa ? "Yes" : "No";
        }).setHeader("FA").setKey("fa").setWidth("70px").setSortable(true);

        Grid.Column<Map<String, Object>> valueColumn = grid.addColumn(row -> formatValue(row.get("value")))
                .setHeader("Tokens/s")
                .setKey("value")
                .setWidth("120px")
                .setSortable(true);
        // Note: setTextAlign may not be available in all Vaadin versions
        valueColumn.setFlexGrow(0);

        grid.addColumn(row -> formatValue(row.get("sourceFile")))
                .setHeader("Source File")
                .setKey("sourceFile")
                .setWidth("200px")
                .setSortable(true);
    }

    private void buildLayout() {
        setSpacing(false);
        setPadding(true);
        setWidthFull();

        H3 header = new H3("Results");
        header.getStyle().setMarginTop("0").setMarginBottom("0.5rem");
        add(header);

        add(grid);
    }

    /**
     * Update the grid with new data.
     */
    public void setData(List<Map<String, Object>> rowData) {
        if (rowData == null) {
            data.clear();
        } else {
            data.clear();
            data.addAll(rowData);
        }
        grid.setItems(data);

        org.slf4j.LoggerFactory.getLogger(BenchmarkGrid.class).debug("Grid updated with {} rows", data.size());
    }

    /**
     * Clear all data from the grid.
     */
    public void clear() {
        data.clear();
        grid.setItems();
    }

    /**
     * Get the number of rows in the grid.
     */
    public int getRowCount() {
        return data.size();
    }

    private String formatValue(Object value) {
        if (value == null) {
            return "-";
        } else if (value instanceof Double doubleVal) {
            return String.format("%.2f", doubleVal);
        } else if (value instanceof Integer intVal) {
            return String.valueOf(intVal);
        } else if (value instanceof Boolean boolVal) {
            return boolVal ? "Yes" : "No";
        }
        return value.toString();
    }

    /**
     * Get the grid component for advanced customization.
     */
    public Grid<Map<String, Object>> getGrid() {
        return grid;
    }
}
