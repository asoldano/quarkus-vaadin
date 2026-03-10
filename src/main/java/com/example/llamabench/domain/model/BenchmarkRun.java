package com.example.llamabench.domain.model;

import java.util.List;
import java.util.Map;

/**
 * Represents a complete benchmark run from llama-bench output.
 */
public record BenchmarkRun(
    String runId,
    String sourceFileId,
    String modelName,
    String modelPath,
    String quantization,
    String backend,
    String gpuInfo,
    String cpuInfo,
    String commandLine,
    BenchmarkMetadata metadata,
    List<BenchmarkSample> samples,
    Map<String, Object> additionalFields
) {
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Get all unique context sizes from samples.
     */
    public List<Integer> getContextSizes() {
        if (samples == null || samples.isEmpty()) {
            return List.of();
        }
        return samples.stream()
                .map(BenchmarkSample::contextSize)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Get all unique batch sizes from samples.
     */
    public List<Integer> getBatchSizes() {
        if (samples == null || samples.isEmpty()) {
            return List.of();
        }
        return samples.stream()
                .map(BenchmarkSample::batchSize)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    public static class Builder {
        private String runId;
        private String sourceFileId;
        private String modelName;
        private String modelPath;
        private String quantization;
        private String backend;
        private String gpuInfo;
        private String cpuInfo;
        private String commandLine;
        private BenchmarkMetadata metadata;
        private List<BenchmarkSample> samples = new java.util.ArrayList<>();
        private Map<String, Object> additionalFields = new java.util.HashMap<>();

        public Builder runId(String id) {
            this.runId = id;
            return this;
        }

        public Builder sourceFileId(String fileId) {
            this.sourceFileId = fileId;
            return this;
        }

        public Builder modelName(String name) {
            this.modelName = name;
            return this;
        }

        public Builder modelPath(String path) {
            this.modelPath = path;
            return this;
        }

        public Builder quantization(String q) {
            this.quantization = q;
            return this;
        }

        public Builder backend(String b) {
            this.backend = b;
            return this;
        }

        public Builder gpuInfo(String info) {
            this.gpuInfo = info;
            return this;
        }

        public Builder cpuInfo(String info) {
            this.cpuInfo = info;
            return this;
        }

        public Builder commandLine(String cmd) {
            this.commandLine = cmd;
            return this;
        }

        public Builder metadata(BenchmarkMetadata meta) {
            this.metadata = meta;
            return this;
        }

        public Builder samples(List<BenchmarkSample> s) {
            this.samples = s != null ? s : new java.util.ArrayList<>();
            return this;
        }

        public Builder additionalFields(Map<String, Object> fields) {
            this.additionalFields = fields;
            return this;
        }

        public BenchmarkRun build() {
            return new BenchmarkRun(
                runId,
                sourceFileId,
                modelName,
                modelPath,
                quantization,
                backend,
                gpuInfo,
                cpuInfo,
                commandLine,
                metadata,
                samples,
                additionalFields
            );
        }
    }
}
