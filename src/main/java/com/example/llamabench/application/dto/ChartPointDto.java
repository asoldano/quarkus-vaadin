package com.example.llamabench.application.dto;

import com.example.llamabench.domain.model.BenchmarkSample;
import com.example.llamabench.domain.util.SeriesKeyBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * DTO representing a single data point for chart rendering.
 */
public record ChartPointDto(
        String id,
        String seriesKey,
        String seriesLabel,
        Double xValue,
        Double yValue,
        Integer contextSize,
        Integer batchSize,
        Integer ubatchSize,
        Boolean flashAttention,
        String modelName,
        String quantization,
        String sourceFile,
        Map<String, Object> tooltipData) {

    public static ChartPointDto fromSample(BenchmarkSample sample, String sourceFileName) {
        String seriesKey = SeriesKeyBuilder.generateSeriesKey(sample);
        String seriesLabel = SeriesKeyBuilder.generateLabel(sample);

        // For line charts, x-axis is typically context size
        Double xValue = (double) (sample.contextSize() != null ? sample.contextSize() : 0);

        // Y-value depends on selected metric - default to tokens_per_second
        Double yValue = sample.tokensPerSecond();

        Map<String, Object> tooltipData = new HashMap<>();
        tooltipData.put("model", sample.rawFields().getOrDefault("model", "Unknown"));
        tooltipData.put("quantization", sample.rawFields().getOrDefault("quantization", "N/A"));
        tooltipData.put("context_size", sample.contextSize());
        tooltipData.put("batch_size", sample.batchSize());
        tooltipData.put("ubatch_size", sample.ubatchSize());
        tooltipData.put("flash_attention", sample.flashAttention());
        tooltipData.put("tokens_per_second", sample.tokensPerSecond());
        tooltipData.put("prompt_pps", sample.promptProcessingTokensPerSecond());
        tooltipData.put("generation_pps", sample.generationTokensPerSecond());
        tooltipData.put("source_file", sourceFileName);

        return new ChartPointDto(
                sample.sampleId() != null ? sample.sampleId() : UUID.randomUUID().toString(),
                seriesKey,
                seriesLabel,
                xValue,
                yValue,
                sample.contextSize(),
                sample.batchSize(),
                sample.ubatchSize(),
                sample.flashAttention(),
                (String) sample.rawFields().getOrDefault("model", "Unknown"),
                (String) sample.rawFields().getOrDefault("quantization", "N/A"),
                sourceFileName,
                tooltipData
        );
    }

    public static ChartPointDto fromSample(BenchmarkSample sample, String seriesKeyOverride, Double xValue, Double yValue, String sourceFileName) {
        ChartPointDto base = fromSample(sample, sourceFileName);

        Map<String, Object> tooltipData = new HashMap<>(base.tooltipData());
        if (xValue != null) {
            tooltipData.put("custom_x", xValue);
        }
        if (yValue != null) {
            tooltipData.put("custom_y", yValue);
        }

        return new ChartPointDto(
                base.id(),
                seriesKeyOverride,
                base.seriesLabel(),
                xValue,
                yValue,
                base.contextSize(),
                base.batchSize(),
                base.ubatchSize(),
                base.flashAttention(),
                base.modelName(),
                base.quantization(),
                base.sourceFile(),
                tooltipData
        );
    }

    /**
     * Get the x-value for scatter charts (prompt processing rate).
     */
    public Double getXScatter() {
        Number pp = (Number) tooltipData().get("prompt_pps");
        return pp != null ? pp.doubleValue() : 0.0;
    }

    /**
     * Get the y-value for scatter charts (generation rate).
     */
    public Double getYScatter() {
        Number tg = (Number) tooltipData().get("generation_pps");
        return tg != null ? tg.doubleValue() : 0.0;
    }
}
