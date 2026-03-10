package com.example.llamabench.ui.state;

import com.example.llamabench.application.dto.ChartPointDto;
import com.example.llamabench.domain.model.BenchmarkFile;
import com.example.llamabench.domain.model.BenchmarkRun;
import com.example.llamabench.domain.model.MetricType;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Centralized UI state management for the benchmark explorer.
 * Uses Vaadin's session-scoped approach for simplicity.
 */
public class UiState {

    private static final String SESSION_ATTR_NAME = "BenchmarkExplorerUiState";

    // Data storage
    private final List<BenchmarkFile> loadedFiles = new CopyOnWriteArrayList<>();
    private final List<BenchmarkRun> allRuns = new CopyOnWriteArrayList<>();
    private final List<ChartPointDto> normalizedPoints = new CopyOnWriteArrayList<>();
    private final List<ChartPointDto> filteredPoints = new CopyOnWriteArrayList<>();

    // Filter state
    private MetricType selectedMetric = MetricType.TOKENS_PER_SECOND;
    private String chartType = "line"; // "line" or "scatter"
    private final Set<String> selectedModels = new HashSet<>();
    private final Set<String> selectedQuantizations = new HashSet<>();
    private final Set<Integer> selectedContextSizes = new HashSet<>();
    private final Set<Integer> selectedBatchSizes = new HashSet<>();
    private final Set<Integer> selectedUbatchSizes = new HashSet<>();
    private final Set<Boolean> selectedFlashAttentions = new HashSet<>();
    private final Set<String> selectedSourceFiles = new HashSet<>();

    // Filter options (available values)
    private List<String> availableModels = new ArrayList<>();
    private List<String> availableQuantizations = new ArrayList<>();
    private List<Integer> availableContextSizes = new ArrayList<>();
    private List<Integer> availableBatchSizes = new ArrayList<>();
    private List<Integer> availableUbatchSizes = new ArrayList<>();
    private List<Boolean> availableFlashAttentions = new ArrayList<>();
    private List<String> availableSourceFiles = new ArrayList<>();

    // UI feedback state
    private String statusMessage;
    private boolean isLoading = false;

    /**
     * Get or create the UiState instance from the current Vaadin session.
     */
    public static UiState getCurrent() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            throw new IllegalStateException("No VaadinSession available");
        }

        synchronized (session) {
            UiState state = (UiState) session.getAttribute(SESSION_ATTR_NAME);
            if (state == null) {
                state = new UiState();
                session.setAttribute(SESSION_ATTR_NAME, state);
            }
            return state;
        }
    }

    /**
     * Reset the UI state to initial values.
     */
    public void reset() {
        loadedFiles.clear();
        allRuns.clear();
        normalizedPoints.clear();
        filteredPoints.clear();

        selectedMetric = MetricType.TOKENS_PER_SECOND;
        chartType = "line";
        selectedModels.clear();
        selectedQuantizations.clear();
        selectedContextSizes.clear();
        selectedBatchSizes.clear();
        selectedUbatchSizes.clear();
        selectedFlashAttentions.clear();
        selectedSourceFiles.clear();

        availableModels.clear();
        availableQuantizations.clear();
        availableContextSizes.clear();
        availableBatchSizes.clear();
        availableUbatchSizes.clear();
        availableFlashAttentions.clear();
        availableSourceFiles.clear();

        statusMessage = null;
        isLoading = false;
    }

    // File management methods

    public void addFile(BenchmarkFile file) {
        loadedFiles.add(file);
    }

    public List<BenchmarkFile> getLoadedFiles() {
        return new ArrayList<>(loadedFiles);
    }

    public void removeFile(String fileId) {
        loadedFiles.removeIf(f -> f.id().equals(fileId));
    }

    // Run management methods

    public void addRuns(List<BenchmarkRun> runs) {
        allRuns.addAll(runs);
    }

    public List<BenchmarkRun> getAllRuns() {
        return new ArrayList<>(allRuns);
    }

    public void clearRuns() {
        allRuns.clear();
    }

    // Point management methods

    public void setNormalizedPoints(List<ChartPointDto> points) {
        normalizedPoints.clear();
        if (points != null) {
            normalizedPoints.addAll(points);
        }
        updateAvailableFilters();
    }

    public List<ChartPointDto> getNormalizedPoints() {
        return new ArrayList<>(normalizedPoints);
    }

    public void setFilteredPoints(List<ChartPointDto> points) {
        filteredPoints.clear();
        if (points != null) {
            filteredPoints.addAll(points);
        }
    }

    public List<ChartPointDto> getFilteredPoints() {
        return new ArrayList<>(filteredPoints);
    }

    // Filter methods

    public MetricType getSelectedMetric() {
        return selectedMetric;
    }

    public void setSelectedMetric(MetricType metric) {
        this.selectedMetric = metric;
    }

    public String getChartType() {
        return chartType;
    }

    public void setChartType(String type) {
        this.chartType = type != null ? type : "line";
    }

    public Set<String> getSelectedModels() {
        return Collections.unmodifiableSet(selectedModels);
    }

    public void setSelectedModels(Set<String> models) {
        selectedModels.clear();
        if (models != null) {
            selectedModels.addAll(models);
        }
    }

    public Set<String> getSelectedQuantizations() {
        return Collections.unmodifiableSet(selectedQuantizations);
    }

    public void setSelectedQuantizations(Set<String> quantizations) {
        selectedQuantizations.clear();
        if (quantizations != null) {
            selectedQuantizations.addAll(quantizations);
        }
    }

    public Set<Integer> getSelectedContextSizes() {
        return Collections.unmodifiableSet(selectedContextSizes);
    }

    public void setSelectedContextSizes(Set<Integer> sizes) {
        selectedContextSizes.clear();
        if (sizes != null) {
            selectedContextSizes.addAll(sizes);
        }
    }

    public Set<Integer> getSelectedBatchSizes() {
        return Collections.unmodifiableSet(selectedBatchSizes);
    }

    public void setSelectedBatchSizes(Set<Integer> sizes) {
        selectedBatchSizes.clear();
        if (sizes != null) {
            selectedBatchSizes.addAll(sizes);
        }
    }

    public Set<Integer> getSelectedUbatchSizes() {
        return Collections.unmodifiableSet(selectedUbatchSizes);
    }

    public void setSelectedUbatchSizes(Set<Integer> sizes) {
        selectedUbatchSizes.clear();
        if (sizes != null) {
            selectedUbatchSizes.addAll(sizes);
        }
    }

    public Set<Boolean> getSelectedFlashAttentions() {
        return Collections.unmodifiableSet(selectedFlashAttentions);
    }

    public void setSelectedFlashAttentions(Set<Boolean> values) {
        selectedFlashAttentions.clear();
        if (values != null) {
            selectedFlashAttentions.addAll(values);
        }
    }

    public Set<String> getSelectedSourceFiles() {
        return Collections.unmodifiableSet(selectedSourceFiles);
    }

    public void setSelectedSourceFiles(Set<String> files) {
        selectedSourceFiles.clear();
        if (files != null) {
            selectedSourceFiles.addAll(files);
        }
    }

    // Available options methods

    public List<String> getAvailableModels() {
        return new ArrayList<>(availableModels);
    }

    public void setAvailableModels(List<String> models) {
        this.availableModels = new ArrayList<>(models);
    }

    public List<String> getAvailableQuantizations() {
        return new ArrayList<>(availableQuantizations);
    }

    public void setAvailableQuantizations(List<String> quantizations) {
        this.availableQuantizations = new ArrayList<>(quantizations);
    }

    public List<Integer> getAvailableContextSizes() {
        return new ArrayList<>(availableContextSizes);
    }

    public void setAvailableContextSizes(List<Integer> sizes) {
        this.availableContextSizes = new ArrayList<>(sizes);
    }

    public List<Integer> getAvailableBatchSizes() {
        return new ArrayList<>(availableBatchSizes);
    }

    public void setAvailableBatchSizes(List<Integer> sizes) {
        this.availableBatchSizes = new ArrayList<>(sizes);
    }

    public List<Integer> getAvailableUbatchSizes() {
        return new ArrayList<>(availableUbatchSizes);
    }

    public void setAvailableUbatchSizes(List<Integer> sizes) {
        this.availableUbatchSizes = new ArrayList<>(sizes);
    }

    public List<Boolean> getAvailableFlashAttentions() {
        return new ArrayList<>(availableFlashAttentions);
    }

    public void setAvailableFlashAttentions(List<Boolean> values) {
        this.availableFlashAttentions = new ArrayList<>(values);
    }

    public List<String> getAvailableSourceFiles() {
        return new ArrayList<>(availableSourceFiles);
    }

    public void setAvailableSourceFiles(List<String> files) {
        this.availableSourceFiles = new ArrayList<>(files);
    }

    // Update available filters from normalized points
    private void updateAvailableFilters() {
        Set<String> models = new HashSet<>();
        Set<String> quantizations = new HashSet<>();
        Set<Integer> contextSizes = new HashSet<>();
        Set<Integer> batchSizes = new HashSet<>();
        Set<Integer> ubatchSizes = new HashSet<>();
        Set<Boolean> flashAttentions = new HashSet<>();
        Set<String> sourceFiles = new HashSet<>();

        for (ChartPointDto point : normalizedPoints) {
            if (point.modelName() != null) models.add(point.modelName());
            if (point.quantization() != null) quantizations.add(point.quantization());
            if (point.contextSize() != null) contextSizes.add(point.contextSize());
            if (point.batchSize() != null) batchSizes.add(point.batchSize());
            if (point.ubatchSize() != null) ubatchSizes.add(point.ubatchSize());
            if (point.flashAttention() != null) flashAttentions.add(point.flashAttention());
            if (point.sourceFile() != null) sourceFiles.add(point.sourceFile());
        }

        this.availableModels = new ArrayList<>(models);
        this.availableQuantizations = new ArrayList<>(quantizations);
        this.availableContextSizes = new ArrayList<>(contextSizes);
        this.availableBatchSizes = new ArrayList<>(batchSizes);
        this.availableUbatchSizes = new ArrayList<>(ubatchSizes);
        this.availableFlashAttentions = new ArrayList<>(flashAttentions);
        this.availableSourceFiles = new ArrayList<>(sourceFiles);
    }

    // Status methods

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String message) {
        this.statusMessage = message;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    // Statistics methods

    public int getTotalFileCount() {
        return loadedFiles.size();
    }

    public int getRunCount() {
        return allRuns.size();
    }

    public int getDataPointCount() {
        return filteredPoints.isEmpty() ? normalizedPoints.size() : filteredPoints.size();
    }
}
