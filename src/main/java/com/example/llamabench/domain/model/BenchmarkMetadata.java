package com.example.llamabench.domain.model;

import java.time.Instant;
import java.util.Map;

/**
 * Represents metadata about a benchmark run.
 */
public record BenchmarkMetadata(
    String llamaCppVersion,
    String buildCommit,
    String buildNumber,
    String deviceName,
    String os,
    Instant testTimestamp,
    String notes,
    Map<String, Object> additionalFields
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String llamaCppVersion;
        private String buildCommit;
        private String buildNumber;
        private String deviceName;
        private String os;
        private Instant testTimestamp;
        private String notes;
        private Map<String, Object> additionalFields = new java.util.HashMap<>();

        public Builder llamaCppVersion(String version) {
            this.llamaCppVersion = version;
            return this;
        }

        public Builder buildCommit(String commit) {
            this.buildCommit = commit;
            return this;
        }

        public Builder buildNumber(String number) {
            this.buildNumber = number;
            return this;
        }

        public Builder deviceName(String name) {
            this.deviceName = name;
            return this;
        }

        public Builder os(String operatingSystem) {
            this.os = operatingSystem;
            return this;
        }

        public Builder testTimestamp(Instant timestamp) {
            this.testTimestamp = timestamp;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder additionalFields(Map<String, Object> fields) {
            this.additionalFields = fields;
            return this;
        }

        public BenchmarkMetadata build() {
            return new BenchmarkMetadata(
                llamaCppVersion,
                buildCommit,
                buildNumber,
                deviceName,
                os,
                testTimestamp,
                notes,
                additionalFields
            );
        }
    }
}
