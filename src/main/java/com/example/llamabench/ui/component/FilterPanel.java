package com.example.llamabench.ui.component;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.data.provider.ListDataProvider;

/**
 * Filter panel component for benchmark data filtering.
 */
public class FilterPanel extends VerticalLayout {

    private final Select<String> chartTypeSelect = new Select<>();
    private final Select<FilterMetric> metricSelect = new Select<>();
    private final MultiSelectComboBox<String> modelFilter = new MultiSelectComboBox<>("Models");
    private final MultiSelectComboBox<String> quantizationFilter = new MultiSelectComboBox<>("Quantizations");
    private final MultiSelectComboBox<Integer> contextSizeFilter = new MultiSelectComboBox<>("Context Sizes");
    private final MultiSelectComboBox<Integer> batchSizeFilter = new MultiSelectComboBox<>("Batch Sizes");
    private final MultiSelectComboBox<Integer> ubatchSizeFilter = new MultiSelectComboBox<>("Ubatch Sizes");
    private final MultiSelectComboBox<String> sourceFileFilter = new MultiSelectComboBox<>("Source Files");
    private final Button resetButton = new Button("Reset Filters", e -> resetFilters());

    // Store available items for later updates
    private java.util.List<FilterMetric> availableMetrics = java.util.Arrays.asList(
            new FilterMetric("tokens_per_second", "Tokens/Second (Overall)"),
            new FilterMetric("pp", "Prompt Processing (tokens/sec)"),
            new FilterMetric("tg", "Generation (tokens/sec)")
    );

    public FilterPanel() {
        initComponents();
        buildLayout();
    }

    private void initComponents() {
        // Chart type selector
        chartTypeSelect.setLabel("Chart Type");
        chartTypeSelect.setItems("Line Chart", "Scatter Plot");
        chartTypeSelect.setValue("Line Chart");
        chartTypeSelect.setWidthFull();

        // Metric selector
        metricSelect.setLabel("Metric");
        metricSelect.setItems(availableMetrics);
        metricSelect.setItemLabelGenerator(m -> m.displayName());
        metricSelect.setValue(availableMetrics.get(0));
        metricSelect.setWidthFull();

        // Configure multi-select filters
        configureMultiSelect(modelFilter);
        configureMultiSelect(quantizationFilter);
        configureMultiSelect(contextSizeFilter);
        configureMultiSelect(batchSizeFilter);
        configureMultiSelect(ubatchSizeFilter);
        configureMultiSelect(sourceFileFilter);

        // Reset button styling - using theme name directly for compatibility
        resetButton.getElement().getClassList().add("lumo-tertiary");
    }

    private void configureMultiSelect(MultiSelectComboBox<?> comboBox) {
        comboBox.setWidthFull();
        comboBox.setClearButtonVisible(true);
    }

    private void buildLayout() {
        setSpacing(false);
        setPadding(true);
        setWidthFull();

        // Header
        H3 header = new H3("Filters");
        header.getStyle().setMarginBottom("0.5rem");
        add(header);

        // Chart configuration section
        VerticalLayout chartConfig = new VerticalLayout(chartTypeSelect, metricSelect);
        chartConfig.setSpacing(true);
        chartConfig.setPadding(false);
        chartConfig.setWidthFull();

        add(chartConfig);

        // Add horizontal layout for side-by-side filters
        HorizontalLayout filtersRow1 = new HorizontalLayout(
                modelFilter, quantizationFilter);
        filtersRow1.setSpacing(true);
        filtersRow1.setWidthFull();
        filtersRow1.setFlexGrow(1, modelFilter, quantizationFilter);

        HorizontalLayout filtersRow2 = new HorizontalLayout(
                contextSizeFilter, batchSizeFilter, ubatchSizeFilter);
        filtersRow2.setSpacing(true);
        filtersRow2.setWidthFull();
        filtersRow2.setFlexGrow(1, contextSizeFilter, batchSizeFilter, ubatchSizeFilter);

        add(filtersRow1);
        add(filtersRow2);

        // Source file filter
        sourceFileFilter.setLabel("Source Files");
        add(sourceFileFilter);

        // Reset button row
        HorizontalLayout buttonRow = new HorizontalLayout(resetButton);
        buttonRow.setSpacing(true);
        buttonRow.setPadding(false);
        buttonRow.setWidthFull();
        buttonRow.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        add(buttonRow);

        // Styling
        getElement().getStyle()
                .set("background-color", "#f8f9fa")
                .set("border-radius", "8px")
                .set("padding", "1rem");
    }

    public void setFilterOptions(
            java.util.Collection<String> models,
            java.util.Collection<String> quantizations,
            java.util.Collection<Integer> contextSizes,
            java.util.Collection<Integer> batchSizes,
            java.util.Collection<Integer> ubatchSizes,
            java.util.Collection<String> sourceFiles) {

        modelFilter.setItems(models);
        quantizationFilter.setItems(quantizations);
        contextSizeFilter.setItems(contextSizes);
        batchSizeFilter.setItems(batchSizes);
        ubatchSizeFilter.setItems(ubatchSizes);
        sourceFileFilter.setItems(sourceFiles);
    }

    public void clearAllFilters() {
        modelFilter.deselectAll();
        quantizationFilter.deselectAll();
        contextSizeFilter.deselectAll();
        batchSizeFilter.deselectAll();
        ubatchSizeFilter.deselectAll();
        sourceFileFilter.deselectAll();
    }

    private void resetFilters() {
        clearAllFilters();
        chartTypeSelect.setValue("Line Chart");
        metricSelect.setValue(availableMetrics.get(0));
        fireEvent(new FiltersResetEvent(this));
    }

    // Getters for filter values
    public Select<String> getChartTypeSelect() { return chartTypeSelect; }
    public Select<FilterMetric> getMetricSelect() { return metricSelect; }
    public MultiSelectComboBox<String> getModelFilter() { return modelFilter; }
    public MultiSelectComboBox<String> getQuantizationFilter() { return quantizationFilter; }
    public MultiSelectComboBox<Integer> getContextSizeFilter() { return contextSizeFilter; }
    public MultiSelectComboBox<Integer> getBatchSizeFilter() { return batchSizeFilter; }
    public MultiSelectComboBox<Integer> getUbatchSizeFilter() { return ubatchSizeFilter; }
    public MultiSelectComboBox<String> getSourceFileFilter() { return sourceFileFilter; }

    // Event support
    public void addFiltersResetListener(ComponentEventListener<FiltersResetEvent> listener) {
        getEventBus().addListener(FiltersResetEvent.class, listener);
    }

    public static class FiltersResetEvent extends ComponentEvent<FilterPanel> {
        public FiltersResetEvent(FilterPanel source) {
            super(source, false);
        }
    }

    // Filter metric record
    public record FilterMetric(String value, String displayName) {}
}
