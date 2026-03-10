package com.example.llamabench.infrastructure.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.example.llamabench.domain.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Parser for llama-bench JSON output files.
 * Uses a tolerant approach with JsonNode to handle variations in the format.
 */
public class LlamaBenchJsonParser {

    private static final Logger LOG = LoggerFactory.getLogger(LlamaBenchJsonParser.class);

    private final ObjectMapper objectMapper;

    public LlamaBenchJsonParser() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Parse a JSON string containing llama-bench output.
     */
    public ParsingResult parse(String jsonContent) {
        try {
            JsonNode root = objectMapper.readTree(jsonContent);

            // Detect the structure and extract runs
            List<BenchmarkRun> runs = new ArrayList<>();
            List<String> warnings = new ArrayList<>();

            if (root.isArray()) {
                // Top-level is an array of runs
                for (int i = 0; i < root.size(); i++) {
                    JsonNode runNode = root.get(i);
                    try {
                        BenchmarkRun run = parseRun(runNode, "run_" + i);
                        if (run != null) {
                            runs.add(run);
                        } else {
                            warnings.add("Could not parse run at index " + i);
                        }
                    } catch (Exception e) {
                        warnings.add("Error parsing run at index " + i + ": " + e.getMessage());
                    }
                }
            } else if (root.isObject()) {
                // Check for common wrapper structures
                JsonNode resultsNode = findResultsNode(root);
                if (resultsNode != null && resultsNode.isArray()) {
                    for (int i = 0; i < resultsNode.size(); i++) {
                        JsonNode runNode = resultsNode.get(i);
                        try {
                            BenchmarkRun run = parseRun(runNode, "run_" + i);
                            if (run != null) {
                                runs.add(run);
                            }
                        } catch (Exception e) {
                            warnings.add("Error parsing run at index " + i + ": " + e.getMessage());
                        }
                    }
                } else {
                    // Single run object
                    BenchmarkRun run = parseRun(root, "run_0");
                    if (run != null) {
                        runs.add(run);
                    }
                }
            }

            if (runs.isEmpty()) {
                if (!warnings.isEmpty()) {
                    return ParsingResult.partial(runs, warnings);
                }
                return ParsingResult.failure("No recognizable benchmark data found in the JSON");
            }

            if (warnings.isEmpty()) {
                LOG.info("Successfully parsed {} benchmark runs", runs.size());
                return ParsingResult.success(runs);
            } else {
                LOG.warn("Parsed {} runs with {} warnings", runs.size(), warnings.size());
                return ParsingResult.partial(runs, warnings);
            }

        } catch (Exception e) {
            LOG.error("Failed to parse JSON: {}", e.getMessage(), e);
            return ParsingResult.failure("Failed to parse JSON: " + e.getMessage());
        }
    }

    /**
     * Find the node containing results in a wrapper structure.
     */
    private JsonNode findResultsNode(JsonNode root) {
        String[] possibleNames = {"results", "data", "runs", "benchmarks", "samples"};
        for (String name : possibleNames) {
            if (root.has(name)) {
                return root.get(name);
            }
        }
        // If the object has fields that look like run data, return the root itself
        if (hasRunFields(root)) {
            return root;
        }
        return null;
    }

    /**
     * Check if a node appears to contain run-level data.
     */
    private boolean hasRunFields(JsonNode node) {
        String[] possibleFields = {"model", "backend", "n_ctx", "n_batch", "tokens_per_second"};
        for (String field : possibleFields) {
            if (node.has(field)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Parse a single benchmark run from a JSON node.
     */
    private BenchmarkRun parseRun(JsonNode node, String defaultId) {
        try {
            // Extract metadata first (if present at run level)
            BenchmarkMetadata metadata = extractMetadata(node);

            // Build the samples list - each run might have multiple data points
            List<BenchmarkSample> samples = extractSamples(node, metadata);

            // If no samples found but we have metrics at the top level, create a single sample
            if (samples.isEmpty()) {
                BenchmarkSample sample = extractTopLevelSample(node);
                if (sample != null) {
                    samples.add(sample);
                }
            }

            String modelName = getStringField(node, "model", "Unknown Model");
            String quantization = getStringField(node, "quantization", getNodeStringField(node, "n_vocab"));

            return BenchmarkRun.builder()
                    .runId(getOrDefault(defaultId, extractStringField(node, "id")))
                    .sourceFileId(extractStringField(node, "file_id"))
                    .modelName(modelName)
                    .modelPath(getStringField(node, "model_path", ""))
                    .quantization(quantization != null ? quantization : "unknown")
                    .backend(getStringField(node, "backend", "unknown"))
                    .gpuInfo(getStringField(node, "device", ""))
                    .cpuInfo(getStringField(node, "cpu", ""))
                    .commandLine(getStringField(node, "cmdline", ""))
                    .metadata(metadata)
                    .samples(samples)
                    .additionalFields(extractAdditionalFields(node, metadata, samples))
                    .build();

        } catch (Exception e) {
            LOG.warn("Failed to parse run: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract metadata from a run node.
     */
    private BenchmarkMetadata extractMetadata(JsonNode node) {
        JsonNode metaNode = null;

        // Try common metadata field names
        if (node.has("metadata")) {
            metaNode = node.get("metadata");
        } else if (node.has("info")) {
            metaNode = node.get("info");
        }

        if (metaNode == null || !metaNode.isObject()) {
            return BenchmarkMetadata.builder().build();
        }

        String llamaCppVersion = getStringField(metaNode, "llama_build_number", "");
        String buildCommit = getStringField(metaNode, "llama_commit", "");
        String deviceName = getStringField(metaNode, "device", "");
        String os = getStringField(metaNode, "os", "");

        // Try to extract timestamp
        Instant timestamp = null;
        if (metaNode.has("timestamp")) {
            try {
                long ts = metaNode.get("timestamp").asLong();
                timestamp = Instant.ofEpochSecond(ts);
            } catch (Exception e) {
                // Ignore timestamp parsing errors
            }
        }

        return BenchmarkMetadata.builder()
                .llamaCppVersion(llamaCppVersion)
                .buildCommit(buildCommit)
                .deviceName(deviceName)
                .os(os)
                .testTimestamp(timestamp)
                .additionalFields(extractAdditionalFields(metaNode, null, null))
                .build();
    }

    /**
     * Extract samples from a run node.
     */
    private List<BenchmarkSample> extractSamples(JsonNode node, BenchmarkMetadata metadata) {
        List<BenchmarkSample> samples = new ArrayList<>();

        // Check for an explicit samples array
        JsonNode samplesNode = null;
        if (node.has("samples")) {
            samplesNode = node.get("samples");
        } else if (node.has("data")) {
            samplesNode = node.get("data");
        }

        if (samplesNode != null && samplesNode.isArray()) {
            for (int i = 0; i < samplesNode.size(); i++) {
                JsonNode sampleNode = samplesNode.get(i);
                BenchmarkSample sample = parseSample(sampleNode, metadata);
                if (sample != null) {
                    samples.add(sample);
                }
            }
        }

        return samples;
    }

    /**
     * Parse a single sample from a JSON node.
     */
    private BenchmarkSample parseSample(JsonNode node, BenchmarkMetadata metadata) {
        try {
            // Extract configuration fields
            Integer contextSize = getIntField(node, "n_ctx");
            if (contextSize == null && node.has("ctx")) {
                contextSize = node.get("ctx").asInt();
            }

            Integer batchSize = getIntField(node, "n_batch");
            if (batchSize == null && node.has("batch")) {
                batchSize = node.get("batch").asInt();
            }

            Integer ubatchSize = getIntField(node, "n_ubatch");
            if (ubatchSize == null && node.has("ubatch")) {
                ubatchSize = node.get("ubatch").asInt();
            }

            Boolean flashAttention = getBooleanField(node, "flash_attn");
            if (flashAttention == null && node.has("fa")) {
                flashAttention = node.get("fa").asBoolean();
            }

            String kvCacheTypeK = getStringField(node, "k_cache_type", "");
            String kvCacheTypeV = getStringField(node, "v_cache_type", "");

            // Extract metric values
            Double tokensPerSecond = getDoubleField(node, "tokens_per_second");
            if (tokensPerSecond == null && node.has("tg")) {
                tokensPerSecond = node.get("tg").asDouble();
            }

            Double promptTokensPerSecond = getDoubleField(node, "pp");
            Double generationTokensPerSecond = getDoubleField(node, "tg");

            // Build raw fields map for tooltip display
            Map<String, Object> rawFields = new HashMap<>();
            node.fields().forEachRemaining(entry -> {
                if (!isMetadataField(entry.getKey())) {
                    rawFields.put(entry.getKey(), convertJsonNodeToObject(entry.getValue()));
                }
            });

            return BenchmarkSample.builder()
                    .sampleId(extractStringField(node, "id"))
                    .runId(extractStringField(node, "run_id"))
                    .contextSize(contextSize)
                    .batchSize(batchSize)
                    .ubatchSize(ubatchSize)
                    .flashAttention(flashAttention)
                    .kvCacheTypeK(kvCacheTypeK)
                    .kvCacheTypeV(kvCacheTypeV)
                    .metricType(MetricType.TOKENS_PER_SECOND)
                    .tokensPerSecond(tokensPerSecond)
                    .promptProcessingTokensPerSecond(promptTokensPerSecond)
                    .generationTokensPerSecond(generationTokensPerSecond)
                    .rawFields(rawFields)
                    .build();

        } catch (Exception e) {
            LOG.warn("Failed to parse sample: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract a sample from top-level node (when no samples array exists).
     */
    private BenchmarkSample extractTopLevelSample(JsonNode node) {
        try {
            // Check if this node has metric values at all
            boolean hasMetrics = node.has("tokens_per_second") ||
                    node.has("tg") || node.has("pp");

            if (!hasMetrics) {
                return null;
            }

            Integer contextSize = getIntField(node, "n_ctx");
            Integer batchSize = getIntField(node, "n_batch");
            Integer ubatchSize = getIntField(node, "n_ubatch");
            Boolean flashAttention = getBooleanField(node, "flash_attn");

            Double tokensPerSecond = getDoubleField(node, "tokens_per_second");
            if (tokensPerSecond == null && node.has("tg")) {
                tokensPerSecond = node.get("tg").asDouble();
            }

            Map<String, Object> rawFields = new HashMap<>();
            node.fields().forEachRemaining(entry -> {
                if (!isMetadataField(entry.getKey())) {
                    rawFields.put(entry.getKey(), convertJsonNodeToObject(entry.getValue()));
                }
            });

            return BenchmarkSample.builder()
                    .contextSize(contextSize)
                    .batchSize(batchSize)
                    .ubatchSize(ubatchSize)
                    .flashAttention(flashAttention)
                    .metricType(MetricType.TOKENS_PER_SECOND)
                    .tokensPerSecond(tokensPerSecond)
                    .promptProcessingTokensPerSecond(getDoubleField(node, "pp"))
                    .generationTokensPerSecond(getDoubleField(node, "tg"))
                    .rawFields(rawFields)
                    .build();

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Check if a field name is metadata (not sample data).
     */
    private boolean isMetadataField(String fieldName) {
        return "metadata".equals(fieldName) || "info".equals(fieldName) ||
                "samples".equals(fieldName) || "data".equals(fieldName);
    }

    /**
     * Convert a JsonNode to a Java object for storage in rawFields.
     */
    private Object convertJsonNodeToObject(JsonNode node) {
        if (node.isNull()) {
            return null;
        } else if (node.isBoolean()) {
            return node.asBoolean();
        } else if (node.isNumber()) {
            if (node.isInt()) {
                return node.asInt();
            }
            return node.asDouble();
        } else if (node.isTextual()) {
            return node.asText();
        } else if (node.isArray()) {
            List<Object> list = new ArrayList<>();
            for (JsonNode element : node) {
                list.add(convertJsonNodeToObject(element));
            }
            return list;
        } else if (node.isObject()) {
            Map<String, Object> map = new HashMap<>();
            node.fields().forEachRemaining(entry -> {
                map.put(entry.getKey(), convertJsonNodeToObject(entry.getValue()));
            });
            return map;
        }
        return node.asText();
    }

    /**
     * Extract additional fields not captured in structured model.
     */
    private Map<String, Object> extractAdditionalFields(JsonNode node, BenchmarkMetadata metadata, List<BenchmarkSample> samples) {
        Map<String, Object> additional = new HashMap<>();

        if (node == null || !node.isObject()) {
            return additional;
        }

        Set<String> structuredFields = Set.of(
                "model", "model_path", "quantization", "backend", "device", "cpu",
                "cmdline", "id", "file_id", "n_ctx", "n_batch", "n_ubatch",
                "flash_attn", "k_cache_type", "v_cache_type", "tokens_per_second",
                "pp", "tg", "samples", "data", "metadata", "info", "timestamp"
        );

        node.fields().forEachRemaining(entry -> {
            if (!structuredFields.contains(entry.getKey())) {
                additional.put(entry.getKey(), convertJsonNodeToObject(entry.getValue()));
            }
        });

        return additional;
    }

    // Helper methods for field extraction

    private String getStringField(JsonNode node, String fieldName, String defaultValue) {
        String value = extractStringField(node, fieldName);
        return value != null ? value : defaultValue;
    }

    private String extractStringField(JsonNode node, String fieldName) {
        if (node.has(fieldName)) {
            JsonNode field = node.get(fieldName);
            if (field.isTextual()) {
                return field.asText();
            } else if (field.isNumber()) {
                return String.valueOf(field.asInt());
            }
        }
        return null;
    }

    private Integer getIntField(JsonNode node, String fieldName) {
        if (node.has(fieldName)) {
            JsonNode field = node.get(fieldName);
            if (field.isNumber()) {
                return field.asInt();
            }
        }
        return null;
    }

    private Double getDoubleField(JsonNode node, String fieldName) {
        if (node.has(fieldName)) {
            JsonNode field = node.get(fieldName);
            if (field.isNumber()) {
                return field.asDouble();
            }
        }
        return null;
    }

    private Boolean getBooleanField(JsonNode node, String fieldName) {
        if (node.has(fieldName)) {
            JsonNode field = node.get(fieldName);
            if (field.isBoolean()) {
                return field.asBoolean();
            } else if (field.isTextual()) {
                String text = field.asText().toLowerCase();
                if ("true".equals(text) || "yes".equals(text) || "1".equals(text)) {
                    return true;
                } else if ("false".equals(text) || "no".equals(text) || "0".equals(text)) {
                    return false;
                }
            }
        }
        return null;
    }

    private String getNodeStringField(JsonNode node, String fieldName) {
        if (node.has(fieldName)) {
            JsonNode field = node.get(fieldName);
            if (field.isTextual()) {
                return field.asText();
            }
        }
        return null;
    }

    private <T> T getOrDefault(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }
}
