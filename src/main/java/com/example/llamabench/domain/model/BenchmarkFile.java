package com.example.llamabench.domain.model;

import java.time.Instant;
import java.util.List;

/**
 * Represents an uploaded benchmark JSON file.
 */
public record BenchmarkFile(
    String id,
    String originalFileName,
    Instant uploadedAt,
    String rawContent,
    List<BenchmarkRun> parsedRuns,
    ImportStatus importStatus,
    String errorMessage
) {
    public static Builder builder() {
        return new Builder();
    }

    public enum ImportStatus {
        SUCCESS,
        PARTIAL_SUCCESS,
        FAILED
    }

    /**
     * Get total number of samples across all runs.
     */
    public int getTotalSampleCount() {
        if (parsedRuns == null) {
            return 0;
        }
        return (int) parsedRuns.stream()
                .flatMap(run -> run.samples().stream())
                .count();
    }

    public static class Builder {
        private String id;
        private String originalFileName;
        private Instant uploadedAt;
        private String rawContent;
        private List<BenchmarkRun> parsedRuns = new java.util.ArrayList<>();
        private ImportStatus importStatus = ImportStatus.SUCCESS;
        private String errorMessage;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder originalFileName(String name) {
            this.originalFileName = name;
            return this;
        }

        public Builder uploadedAt(Instant timestamp) {
            this.uploadedAt = timestamp;
            return this;
        }

        public Builder rawContent(String content) {
            this.rawContent = content;
            return this;
        }

        public Builder parsedRuns(List<BenchmarkRun> runs) {
            this.parsedRuns = runs != null ? runs : new java.util.ArrayList<>();
            return this;
        }

        public Builder importStatus(ImportStatus status) {
            this.importStatus = status;
            return this;
        }

        public Builder errorMessage(String message) {
            this.errorMessage = message;
            return this;
        }

        public BenchmarkFile build() {
            return new BenchmarkFile(
                id,
                originalFileName,
                uploadedAt,
                rawContent,
                parsedRuns,
                importStatus,
                errorMessage
            );
        }
    }
}
