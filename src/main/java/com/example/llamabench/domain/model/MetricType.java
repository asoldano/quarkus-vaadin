package com.example.llamabench.domain.model;

/**
 * Enum representing the supported benchmark metrics.
 */
public enum MetricType {
    TOKENS_PER_SECOND("tokens_per_second", "Tokens/sec (Overall)", "All tokens per second"),
    PROMPT_TOKENS_PER_SECOND("pp", "Prompt T/s", "Prompt processing tokens per second"),
    GENERATION_TOKENS_PER_SECOND("tg", "Generation T/s", "Text generation tokens per second");

    private final String jsonField;
    private final String displayName;
    private final String description;

    MetricType(String jsonField, String displayName, String description) {
        this.jsonField = jsonField;
        this.displayName = displayName;
        this.description = description;
    }

    public String getJsonField() {
        return jsonField;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Find MetricType by its JSON field name.
     */
    public static MetricType fromJsonField(String fieldName) {
        for (MetricType type : values()) {
            if (type.jsonField.equals(fieldName)) {
                return type;
            }
        }
        // Default to TOKENS_PER_SECOND for unknown fields
        return TOKENS_PER_SECOND;
    }
}
