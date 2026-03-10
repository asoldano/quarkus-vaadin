package com.example.llamabench.application.service;

import com.example.llamabench.application.dto.ChartPointDto;
import com.example.llamabench.application.dto.ChartSeriesDto;
import com.example.llamabench.domain.model.BenchmarkSample;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for building chart data from benchmark samples.
 */
@ApplicationScoped
public class ChartDataService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Build chart series grouped by various criteria.
     */
    public List<ChartSeriesDto> buildLineChartSeries(List<ChartPointDto> points) {
        // Group points by series key (model + quantization + params)
        Map<String, List<ChartPointDto>> grouped = points.stream()
                .collect(Collectors.groupingBy(ChartPointDto::seriesKey));

        return grouped.entrySet().stream()
                .map(entry -> {
                    ChartSeriesDto series = new ChartSeriesDto(entry.getKey());
                    // Sort by context size for line chart
                    List<ChartPointDto> sortedPoints = entry.getValue().stream()
                            .sorted(Comparator.comparing(p -> p.contextSize() != null ? p.contextSize() : 0))
                            .toList();
                    sortedPoints.forEach(series::addDataPoint);
                    return series;
                })
                .collect(Collectors.toList());
    }

    /**
     * Build scatter chart data (prompt PPS vs generation PPS).
     */
    public List<ChartSeriesDto> buildScatterChartSeries(List<ChartPointDto> points) {
        // For scatter, we might want to group by model only for cleaner visualization
        Map<String, List<ChartPointDto>> grouped = points.stream()
                .collect(Collectors.groupingBy(p -> p.modelName() + " (" + p.quantization() + ")"));

        return grouped.entrySet().stream()
                .map(entry -> {
                    ChartSeriesDto series = new ChartSeriesDto(entry.getKey());
                    entry.getValue().forEach(series::addDataPoint);
                    return series;
                })
                .collect(Collectors.toList());
    }

    /**
     * Build ECharts options JSON for a line chart.
     */
    public String buildLineChartOptions(List<ChartSeriesDto> series, String title) {
        Map<String, Object> options = new LinkedHashMap<>();

        // Title
        Map<String, Object> titleObj = new LinkedHashMap<>();
        titleObj.put("text", title != null ? title : "Benchmark Results - Tokens/Second by Context Size");
        titleObj.put("left", "center");
        options.put("title", titleObj);

        // Tooltip
        Map<String, Object> tooltip = buildTooltip(true);
        options.put("tooltip", tooltip);

        // Legend
        Map<String, Object> legend = new LinkedHashMap<>();
        List<String> seriesNames = series.stream()
                .map(ChartSeriesDto::getName)
                .collect(Collectors.toList());
        legend.put("data", seriesNames);
        legend.put("type", "scroll");
        options.put("legend", legend);

        // X-axis (context size)
        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "category");
        xAxis.put("name", "Context Size");
        xAxis.put("nameLocation", "middle");
        xAxis.put("nameGap", 30);
        options.put("xAxis", xAxis);

        // Y-axis (tokens per second)
        Map<String, Object> yAxis = new LinkedHashMap<>();
        yAxis.put("type", "value");
        yAxis.put("name", "Tokens/Second");
        options.put("yAxis", yAxis);

        // Series
        List<Map<String, Object>> echartsSeries = series.stream()
                .map(this::buildLineSeriesOptions)
                .collect(Collectors.toList());
        options.put("series", echartsSeries);

        // Responsive settings
        Map<String, Object> responsive = new LinkedHashMap<>();
        responsive.put("resize", true);
        options.put("responsive", responsive);

        return toJson(options);
    }

    /**
     * Build ECharts options JSON for a scatter chart.
     */
    public String buildScatterChartOptions(List<ChartSeriesDto> series, String title) {
        Map<String, Object> options = new LinkedHashMap<>();

        // Title
        Map<String, Object> titleObj = new LinkedHashMap<>();
        titleObj.put("text", title != null ? title : "Prompt PPS vs Generation PPS");
        titleObj.put("left", "center");
        options.put("title", titleObj);

        // Tooltip
        Map<String, Object> tooltip = buildTooltip(false);
        options.put("tooltip", tooltip);

        // Legend
        Map<String, Object> legend = new LinkedHashMap<>();
        List<String> seriesNames = series.stream()
                .map(ChartSeriesDto::getName)
                .collect(Collectors.toList());
        legend.put("data", seriesNames);
        legend.put("type", "scroll");
        options.put("legend", legend);

        // X-axis (prompt processing PPS)
        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "value");
        xAxis.put("name", "Prompt Processing (tokens/sec)");
        xAxis.put("min", 0);
        options.put("xAxis", xAxis);

        // Y-axis (generation PPS)
        Map<String, Object> yAxis = new LinkedHashMap<>();
        yAxis.put("type", "value");
        yAxis.put("name", "Generation (tokens/sec)");
        yAxis.put("min", 0);
        options.put("yAxis", yAxis);

        // Series (scatter type)
        List<Map<String, Object>> echartsSeries = series.stream()
                .map(this::buildScatterSeriesOptions)
                .collect(Collectors.toList());
        options.put("series", echartsSeries);

        return toJson(options);
    }

    /**
     * Build tooltip configuration.
     */
    private Map<String, Object> buildTooltip(boolean isLineChart) {
        Map<String, Object> tooltip = new LinkedHashMap<>();
        tooltip.put("trigger", "axis");
        tooltip.put("alwaysShowContent", true);

        // Custom formatter for rich tooltips
        String formatter = isLineChart ?
                "{b}<br/>" +
                "{a0}: {c0}<br/>" +
                "Model: {@model}<br/>" +
                "Quantization: {@quantization}<br/>" +
                "Context: {@context_size}<br/>" +
                "Batch: {@batch_size}<br/>" +
                "Flash Attention: {@flash_attention}<br/>" +
                "Prompt PPS: {@prompt_pps}<br/>" +
                "Generation PPS: {@generation_pps}" :
                "{b0}: {c0}<br/>" +
                "Model: {@model}<br/>" +
                "Quantization: {@quantization}<br/>" +
                "Context: {@context_size}<br/>" +
                "Batch: {@batch_size}<br/>" +
                "Prompt PPS: {c0}<br/>" +
                "Generation PPS: {c1}";

        tooltip.put("formatter", formatter);
        return tooltip;
    }

    /**
     * Build ECharts series options for a line chart.
     */
    private Map<String, Object> buildLineSeriesOptions(ChartSeriesDto series) {
        Map<String, Object> opts = new LinkedHashMap<>();
        opts.put("name", series.getName());
        opts.put("type", "line");
        opts.put("data", series.getEChartData());
        opts.put("smooth", true);
        opts.put("symbolSize", 8);

        // Add line style
        Map<String, Object> lineStyle = new LinkedHashMap<>();
        lineStyle.put("width", 2);
        opts.put("lineStyle", lineStyle);

        // Add item style for markers
        Map<String, Object> itemStyle = new LinkedHashMap<>();
        opts.put("itemStyle", itemStyle);

        return opts;
    }

    /**
     * Build ECharts series options for a scatter chart.
     */
    private Map<String, Object> buildScatterSeriesOptions(ChartSeriesDto series) {
        Map<String, Object> opts = new LinkedHashMap<>();
        opts.put("name", series.getName());
        opts.put("type", "scatter");
        opts.put("data", series.getScatterData());
        opts.put("symbolSize", 10);

        // Add item style
        Map<String, Object> itemStyle = new LinkedHashMap<>();
        opts.put("itemStyle", itemStyle);

        return opts;
    }

    /**
     * Convert a map to JSON string.
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize chart options", e);
        }
    }

    /**
     * Build a flat list of all points with additional info for the results grid.
     */
    public List<Map<String, Object>> buildGridData(List<ChartPointDto> points) {
        return points.stream()
                .map(point -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", point.id());
                    row.put("series", point.seriesKey());
                    row.put("model", point.modelName());
                    row.put("quantization", point.quantization());
                    row.put("context", point.contextSize());
                    row.put("batch", point.batchSize());
                    row.put("ubatch", point.ubatchSize());
                    row.put("flashAttention", point.flashAttention());
                    row.put("metric", "Tokens/Second");
                    row.put("value", point.yValue());
                    row.put("sourceFile", point.sourceFile());
                    return row;
                })
                .collect(Collectors.toList());
    }

    /**
     * Get available filter options from a list of points.
     */
    public FilterOptions buildFilterOptions(List<ChartPointDto> points) {
        Set<String> models = new HashSet<>();
        Set<String> quantizations = new HashSet<>();
        Set<Integer> contextSizes = new HashSet<>();
        Set<Integer> batchSizes = new HashSet<>();
        Set<Integer> ubatchSizes = new HashSet<>();
        Set<Boolean> flashAttentions = new HashSet<>();
        Set<String> sourceFiles = new HashSet<>();

        for (ChartPointDto point : points) {
            if (point.modelName() != null) models.add(point.modelName());
            if (point.quantization() != null) quantizations.add(point.quantization());
            if (point.contextSize() != null) contextSizes.add(point.contextSize());
            if (point.batchSize() != null) batchSizes.add(point.batchSize());
            if (point.ubatchSize() != null) ubatchSizes.add(point.ubatchSize());
            if (point.flashAttention() != null) flashAttentions.add(point.flashAttention());
            if (point.sourceFile() != null) sourceFiles.add(point.sourceFile());
        }

        return new FilterOptions(
                new ArrayList<>(models),
                new ArrayList<>(quantizations),
                new ArrayList<>(contextSizes),
                new ArrayList<>(batchSizes),
                new ArrayList<>(ubatchSizes),
                new ArrayList<>(flashAttentions),
                new ArrayList<>(sourceFiles)
        );
    }

    /**
     * Record for filter options.
     */
    public record FilterOptions(
            List<String> models,
            List<String> quantizations,
            List<Integer> contextSizes,
            List<Integer> batchSizes,
            List<Integer> ubatchSizes,
            List<Boolean> flashAttentions,
            List<String> sourceFiles
    ) {}
}
