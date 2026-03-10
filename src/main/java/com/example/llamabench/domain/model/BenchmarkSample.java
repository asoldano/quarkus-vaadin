package com.example.llamabench.domain.model;

import java.util.Map;

/**
 * Represents a single benchmark data point (sample) from llama-bench output.
 */
public record BenchmarkSample(
    String sampleId,
    String runId,
    Integer contextSize,
    Integer batchSize,
    Integer ubatchSize,
    Boolean flashAttention,
    String kvCacheTypeK,
    String kvCacheTypeV,
    MetricType metricType,
    Double tokensPerSecond,
    Double promptProcessingTokensPerSecond,
    Double generationTokensPerSecond,
    Map<String, Object> rawFields
) {
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Get the value for the currently selected metric type.
     */
    public Double getMetricValue(MetricType type) {
        return switch (type) {
            case TOKENS_PER_SECOND -> tokensPerSecond;
            case PROMPT_TOKENS_PER_SECOND -> promptProcessingTokensPerSecond;
            case GENERATION_TOKENS_PER_SECOND -> generationTokensPerSecond;
        };
    }

    public static class Builder {
        private String sampleId;
        private String runId;
        private Integer contextSize;
        private Integer batchSize;
        private Integer ubatchSize;
        private Boolean flashAttention;
        private String kvCacheTypeK;
        private String kvCacheTypeV;
        private MetricType metricType = MetricType.TOKENS_PER_SECOND;
        private Double tokensPerSecond;
        private Double promptProcessingTokensPerSecond;
        private Double generationTokensPerSecond;
        private Map<String, Object> rawFields = new java.util.HashMap<>();

        public Builder sampleId(String id) {
            this.sampleId = id;
            return this;
        }

        public Builder runId(String runId) {
            this.runId = runId;
            return this;
        }

        public Builder contextSize(Integer size) {
            this.contextSize = size;
            return this;
        }

        public Builder batchSize(Integer size) {
            this.batchSize = size;
            return this;
        }

        public Builder ubatchSize(Integer size) {
            this.ubatchSize = size;
            return this;
        }

        public Builder flashAttention(Boolean enabled) {
            this.flashAttention = enabled;
            return this;
        }

        public Builder kvCacheTypeK(String type) {
            this.kvCacheTypeK = type;
            return this;
        }

        public Builder kvCacheTypeV(String type) {
            this.kvCacheTypeV = type;
            return this;
        }

        public Builder metricType(MetricType type) {
            this.metricType = type;
            return this;
        }

        public Builder tokensPerSecond(Double value) {
            this.tokensPerSecond = value;
            return this;
        }

        public Builder promptProcessingTokensPerSecond(Double value) {
            this.promptProcessingTokensPerSecond = value;
            return this;
        }

        public Builder generationTokensPerSecond(Double value) {
            this.generationTokensPerSecond = value;
            return this;
        }

        public Builder rawFields(Map<String, Object> fields) {
            this.rawFields = fields;
            return this;
        }

        public BenchmarkSample build() {
            return new BenchmarkSample(
                sampleId,
                runId,
                contextSize,
                batchSize,
                ubatchSize,
                flashAttention,
                kvCacheTypeK,
                kvCacheTypeV,
                metricType,
                tokensPerSecond,
                promptProcessingTokensPerSecond,
                generationTokensPerSecond,
                rawFields
            );
        }
    }
}
