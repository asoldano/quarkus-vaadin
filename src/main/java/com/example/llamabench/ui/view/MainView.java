package com.example.llamabench.ui.view;

import com.example.llamabench.application.dto.ChartPointDto;
import com.example.llamabench.application.dto.ChartSeriesDto;
import com.example.llamabench.application.service.BenchmarkImportService;
import com.example.llamabench.application.service.ChartDataService;
import com.example.llamabench.application.service.FilterService;
import com.example.llamabench.domain.model.BenchmarkFile;
import com.example.llamabench.domain.model.BenchmarkRun;
import com.example.llamabench.domain.model.MetricType;
import com.example.llamabench.ui.component.BenchmarkGrid;
import com.example.llamabench.ui.component.EChartComponent;
import com.example.llamabench.ui.component.FilterPanel;
import com.example.llamabench.ui.state.UiState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Main view for the Llama Bench Visual Explorer application.
 */
@Route("")
@PageTitle("Llama Bench Visual Explorer")
public class MainView extends VerticalLayout {

    private static final Logger LOG = LoggerFactory.getLogger(MainView.class);

    private final UiState uiState;
    private final BenchmarkImportService importService;
    private final ChartDataService chartService;
    private final FilterService filterService;
    private final MemoryBuffer uploadBuffer;

    // UI Components - non-final to allow proper initialization order
    private Div statusMessage;
    private Div fileSummary;
    private EChartComponent chartComponent;
    private Div chartContainer;
    private BenchmarkGrid resultsGrid;
    private FilterPanel filterPanel;
    private Upload uploadComponent;

    public MainView() {
        this.uiState = UiState.getCurrent();
        this.importService = new BenchmarkImportService();
        this.chartService = new ChartDataService();
        this.filterService = new FilterService();
        this.uploadBuffer = new MemoryBuffer();

        buildLayout();
        setupEventListeners();
        updateUI();
    }

    private void buildLayout() {
        setSpacing(false);
        setPadding(true);
        setWidthFull();
        setMaxWidth("1400px");

        // Initialize status and file summary first
        statusMessage = new Div();
        fileSummary = new Div();

        // Header with title
        HorizontalLayout header = new HorizontalLayout(createHeaderSection());
        header.setSpacing(true);
        header.setWidthFull();

        // Upload component - using single file upload for simplicity
        uploadComponent = new Upload(uploadBuffer);
        uploadComponent.setAcceptedFileTypes(".json");

        Button resetButton = new Button("Reset All Data", e -> handleReset());
        resetButton.getElement().getClassList().add("lumo-error");

        HorizontalLayout topActions = new HorizontalLayout(uploadComponent, resetButton);
        topActions.setSpacing(true);

        // Chart component
        chartComponent = new EChartComponent();
        chartContainer = new Div(chartComponent);

        // Filter panel
        filterPanel = new FilterPanel();

        // Results grid
        resultsGrid = new BenchmarkGrid();

        // Add all components to layout
        add(header, topActions, statusMessage, fileSummary);

        // Main content area with filters and chart
        HorizontalLayout mainContent = new HorizontalLayout(filterPanel, chartContainer);
        mainContent.setSpacing(true);
        mainContent.setWidthFull();
        filterPanel.setWidth("300px");
        chartContainer.setSizeFull();
        add(mainContent);

        // Results grid
        add(resultsGrid);

        // Initial status
        showWelcomeMessage();
    }

    private Div createHeaderSection() {
        Div section = new Div();
        H1 title = new H1("Llama Bench Visual Explorer");
        title.getStyle().setMargin("0").setFontSize("1.5rem");
        Paragraph subtitle = new Paragraph("Compare and analyze LLM benchmark results");
        subtitle.getStyle().setColor("#666").setFontSize("0.95rem").setMarginTop("0.25rem");
        section.add(title, subtitle);
        return section;
    }

    private void setupEventListeners() {
        // Chart type selector
        filterPanel.getChartTypeSelect().addValueChangeListener(e -> {
            uiState.setChartType(e.getValue());
            updateChart();
        });

        // Metric selector
        filterPanel.getMetricSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                String metricValue = e.getValue().value();
                MetricType metricType;
                switch (metricValue) {
                    case "pp" -> metricType = MetricType.PROMPT_TOKENS_PER_SECOND;
                    case "tg" -> metricType = MetricType.GENERATION_TOKENS_PER_SECOND;
                    default -> metricType = MetricType.TOKENS_PER_SECOND;
                }
                uiState.setSelectedMetric(metricType);
            }
            updateChart();
            updateGrid();
        });

        // Filter change listeners
        filterPanel.getModelFilter().addValueChangeListener(e -> {
            uiState.setSelectedModels(new HashSet<>(e.getValue()));
            applyFilters();
        });

        filterPanel.getQuantizationFilter().addValueChangeListener(e -> {
            uiState.setSelectedQuantizations(new HashSet<>(e.getValue()));
            applyFilters();
        });

        filterPanel.getContextSizeFilter().addValueChangeListener(e -> {
            uiState.setSelectedContextSizes(new HashSet<>(e.getValue()));
            applyFilters();
        });

        filterPanel.getBatchSizeFilter().addValueChangeListener(e -> {
            uiState.setSelectedBatchSizes(new HashSet<>(e.getValue()));
            applyFilters();
        });

        filterPanel.getUbatchSizeFilter().addValueChangeListener(e -> {
            uiState.setSelectedUbatchSizes(new HashSet<>(e.getValue()));
            applyFilters();
        });

        filterPanel.getSourceFileFilter().addValueChangeListener(e -> {
            uiState.setSelectedSourceFiles(new HashSet<>(e.getValue()));
            applyFilters();
        });

        // Reset filters button
        filterPanel.addFiltersResetListener(event -> {
            applyFilters();
            updateUI();
        });

        // Upload succeeded listener - simplified for Vaadin 24 compatibility
        uploadComponent.addSucceededListener(event -> {
            String fileName = event.getFileName();
            // Read from the buffer's input stream
            try (InputStream input = uploadBuffer.getInputStream()) {
                byte[] data = input.readAllBytes();
                String content = new String(data, StandardCharsets.UTF_8);
                processUploadedFile(fileName, content);
            } catch (Exception e) {
                LOG.error("Error reading uploaded file", e);
                showError("Failed to read file: " + e.getMessage());
            }
        });

        uploadComponent.addFailedListener(event -> {
            showError("Upload failed");
        });
    }

    private void processUploadedFile(String fileName, String content) {
        uiState.setLoading(true);

        try {
            // Import the file
            BenchmarkFile file = importService.importFile(fileName, content);
            uiState.addFile(file);

            if (file.importStatus() == BenchmarkFile.ImportStatus.FAILED) {
                showError("Failed to parse " + fileName + ": " + file.errorMessage());
            } else if (file.importStatus() == BenchmarkFile.ImportStatus.PARTIAL_SUCCESS) {
                showWarning("Partially imported " + fileName + ": " + file.errorMessage());
            } else {
                showSuccess("Successfully imported " + fileName + " with " + file.getTotalSampleCount() + " samples");
            }

            // Add runs to state
            uiState.addRuns(file.parsedRuns());

            // Build normalized points from all runs
            buildNormalizedPoints();

            // Update UI
            updateUI();

        } catch (Exception e) {
            LOG.error("Error processing uploaded file", e);
            showError("Error processing file: " + e.getMessage());
        } finally {
            uiState.setLoading(false);
        }
    }

    private void buildNormalizedPoints() {
        List<ChartPointDto> points = new ArrayList<>();

        for (BenchmarkFile file : uiState.getLoadedFiles()) {
            if (file.importStatus() == BenchmarkFile.ImportStatus.FAILED) continue;

            String sourceName = file.originalFileName();
            for (BenchmarkRun run : file.parsedRuns()) {
                for (var sample : run.samples()) {
                    if (sample.tokensPerSecond() != null ||
                            sample.promptProcessingTokensPerSecond() != null ||
                            sample.generationTokensPerSecond() != null) {
                        points.add(ChartPointDto.fromSample(sample, sourceName));
                    }
                }
            }
        }

        uiState.setNormalizedPoints(points);
    }

    private void applyFilters() {
        List<ChartPointDto> allPoints = uiState.getNormalizedPoints();
        List<ChartPointDto> filtered = filterService.applyFilters(
                allPoints,
                uiState.getSelectedModels(),
                uiState.getSelectedQuantizations(),
                uiState.getSelectedContextSizes(),
                uiState.getSelectedBatchSizes(),
                uiState.getSelectedUbatchSizes(),
                uiState.getSelectedFlashAttentions(),
                uiState.getSelectedSourceFiles()
        );

        uiState.setFilteredPoints(filtered);
        updateChart();
        updateGrid();

        // Update filter summary
        String summary = filterService.getFilterSummary(
                uiState.getSelectedModels(),
                uiState.getSelectedQuantizations(),
                uiState.getSelectedContextSizes()
        );
        fileSummary.setText("Showing " + filtered.size() + " of " + allPoints.size() + " data points. " + summary);
    }

    private void updateChart() {
        List<ChartPointDto> points = uiState.getFilteredPoints().isEmpty()
                ? uiState.getNormalizedPoints()
                : uiState.getFilteredPoints();

        if (points.isEmpty()) {
            showNoDataMessage();
            return;
        }

        String chartType = uiState.getChartType();
        List<ChartSeriesDto> series;

        if ("scatter".equals(chartType)) {
            series = chartService.buildScatterChartSeries(points);
        } else {
            series = chartService.buildLineChartSeries(points);
        }

        String title = uiState.getSelectedMetric().getDisplayName() + " - " +
                ("scatter".equals(chartType) ? "Prompt PPS vs Generation PPS" : "by Context Size");

        String optionsJson;
        if ("scatter".equals(chartType)) {
            optionsJson = chartService.buildScatterChartOptions(series, title);
        } else {
            optionsJson = chartService.buildLineChartOptions(series, title);
        }

        chartComponent.setOptions(optionsJson);
    }

    private void updateGrid() {
        List<ChartPointDto> points = uiState.getFilteredPoints().isEmpty()
                ? uiState.getNormalizedPoints()
                : uiState.getFilteredPoints();

        List<Map<String, Object>> gridData = chartService.buildGridData(points);
        resultsGrid.setData(gridData);
    }

    private void updateUI() {
        // Update filter options
        List<ChartPointDto> points = uiState.getNormalizedPoints();
        if (!points.isEmpty()) {
            var options = chartService.buildFilterOptions(points);
            filterPanel.setFilterOptions(
                    options.models(),
                    options.quantizations(),
                    options.contextSizes(),
                    options.batchSizes(),
                    options.ubatchSizes(),
                    options.sourceFiles()
            );

            // Set default selection to all items
            if (!options.models().isEmpty()) {
                filterPanel.getModelFilter().setValue(new HashSet<>(options.models()));
            }
        }

        applyFilters();
        updateFileSummary();
    }

    private void updateFileSummary() {
        int files = uiState.getTotalFileCount();
        int runs = uiState.getRunCount();
        int points = uiState.getDataPointCount();

        StringBuilder summary = new StringBuilder();
        if (files > 0) {
            summary.append(files).append(" file(s), ");
            summary.append(runs).append(" run(s), ");
            summary.append(points).append(" data point(s)");
        } else {
            summary.append("No files loaded yet");
        }

        fileSummary.setText(summary.toString());
    }

    private void handleReset() {
        uiState.reset();
        chartComponent.clear();
        resultsGrid.clear();
        filterPanel.clearAllFilters();
        updateFileSummary();
        showWelcomeMessage();
    }

    // Message display methods

    private void showWelcomeMessage() {
        statusMessage.setText("Upload llama-bench JSON files to get started.");
        statusMessage.getStyle()
                .set("display", "block")
                .set("background-color", "#e3f2fd")
                .set("border", "1px solid #90caf9")
                .set("color", "#1565c0")
                .set("padding", "0.75rem")
                .set("border-radius", "8px");
    }

    private void showMessage(String message, String bgColor, String borderColor) {
        statusMessage.setText(message);
        statusMessage.getStyle()
                .set("display", "block")
                .set("background-color", bgColor)
                .set("border", "1px solid " + borderColor)
                .set("color", "#333")
                .set("padding", "0.75rem")
                .set("border-radius", "8px");
    }

    private void showSuccess(String message) {
        showMessage(message, "#d4edda", "#c3e6cb");
    }

    private void showWarning(String message) {
        showMessage(message, "#fff3cd", "#ffeeba");
    }

    private void showError(String message) {
        showMessage(message, "#f8d7da", "#f5c6cb");
    }

    private void showNoDataMessage() {
        // Just clear the chart for now - could add a proper placeholder
        chartComponent.clear();
    }
}
