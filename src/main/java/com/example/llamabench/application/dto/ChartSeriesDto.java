package com.example.llamabench.application.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DTO representing a chart series for ECharts rendering.
 */
public class ChartSeriesDto {

    private final String name;
    private final List<ChartPointDto> data = new ArrayList<>();
    private final Map<String, Object> additionalOptions;

    public ChartSeriesDto(String name) {
        this(name, null);
    }

    public ChartSeriesDto(String name, Map<String, Object> additionalOptions) {
        this.name = name;
        this.additionalOptions = additionalOptions != null ? additionalOptions : new java.util.HashMap<>();
    }

    public String getName() {
        return name;
    }

    public List<ChartPointDto> getData() {
        return data;
    }

    public Map<String, Object> getAdditionalOptions() {
        return additionalOptions;
    }

    /**
     * Add a data point to this series.
     */
    public void addDataPoint(ChartPointDto point) {
        data.add(point);
    }

    /**
     * Get the number of points in this series.
     */
    public int getDataCount() {
        return data.size();
    }

    /**
     * Convert to ECharts-ready format (list of values or [x, y] pairs).
     */
    public List<Object> getEChartData() {
        List<Object> result = new ArrayList<>();
        for (ChartPointDto point : data) {
            // For line charts: [xValue, yValue]
            result.add(new Object[]{point.xValue(), point.yValue()});
        }
        return result;
    }

    /**
     * Convert to scatter chart format.
     */
    public List<Object> getScatterData() {
        List<Object> result = new ArrayList<>();
        for (ChartPointDto point : data) {
            // For scatter: [xScatter, yScatter] where x=prompt PPS, y=generation PPS
            result.add(new Object[]{point.getXScatter(), point.getYScatter()});
        }
        return result;
    }

    /**
     * Get unique context sizes in this series.
     */
    public List<Integer> getContextSizes() {
        return data.stream()
                .map(ChartPointDto::contextSize)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Get the model name for this series.
     */
    public String getModelName() {
        if (data.isEmpty()) {
            return "Unknown";
        }
        return data.get(0).modelName();
    }

    /**
     * Get the quantization for this series.
     */
    public String getQuantization() {
        if (data.isEmpty()) {
            return "N/A";
        }
        return data.get(0).quantization();
    }
}
