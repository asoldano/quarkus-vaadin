package com.example.llamabench.domain.util;

import com.example.llamabench.domain.model.BenchmarkSample;

/**
 * Utility class for generating series keys from benchmark samples.
 * The series key determines how data points are grouped in charts.
 */
public class SeriesKeyBuilder {

    private static final String DELIMITER = " | ";

    /**
     * Generate a human-readable series key from a sample.
     * Format: modelName | quantization | fa=flashAttention | b=batchSize | ub=ubatchSize
     */
    public static String generateSeriesKey(BenchmarkSample sample) {
        StringBuilder key = new StringBuilder();

        // Model name (required)
        appendField(key, sample.rawFields().get("model"), "Unknown Model");

        key.append(DELIMITER);

        // Quantization
        appendField(key, sample.rawFields().get("quantization"), "N/A");

        key.append(DELIMITER);

        // Flash attention
        Boolean fa = (Boolean) sample.flashAttention();
        key.append("fa=").append(fa != null ? fa : false);

        key.append(DELIMITER);

        // Batch size
        Integer batch = sample.batchSize();
        key.append("b=").append(batch != null ? batch : "N/A");

        key.append(DELIMITER);

        // Ubatch size
        Integer ubatch = sample.ubatchSize();
        key.append("ub=").append(ubatch != null ? ubatch : "N/A");

        return key.toString();
    }

    /**
     * Generate a simplified series key (just model + quantization).
     */
    public static String generateSimpleSeriesKey(BenchmarkSample sample) {
        StringBuilder key = new StringBuilder();

        appendField(key, sample.rawFields().get("model"), "Unknown Model");
        key.append(DELIMITER);
        appendField(key, sample.rawFields().get("quantization"), "N/A");

        return key.toString();
    }

    /**
     * Generate a series key suitable for chart labels.
     */
    public static String generateLabel(BenchmarkSample sample) {
        StringBuilder label = new StringBuilder();

        appendField(label, sample.rawFields().get("model"), "Unknown Model");
        label.append(" (");
        appendField(label, sample.rawFields().get("quantization"), "N/A");
        label.append(")");

        return label.toString();
    }

    /**
     * Append a field value to the builder, handling nulls.
     */
    private static void appendField(StringBuilder builder, Object value, String defaultValue) {
        if (value == null) {
            builder.append(defaultValue);
        } else {
            builder.append(value.toString());
        }
    }

    /**
     * Extract a comparable label for grouping (without detailed params).
     */
    public static String extractGroupKey(BenchmarkSample sample, String... fields) {
        StringBuilder key = new StringBuilder();

        for (int i = 0; i < fields.length; i++) {
            String field = fields[i];
            Object value = sample.rawFields().get(field);

            if (i > 0) {
                key.append(DELIMITER);
            }

            if (value == null) {
                key.append("N/A");
            } else {
                key.append(value.toString());
            }
        }

        return key.toString();
    }
}
