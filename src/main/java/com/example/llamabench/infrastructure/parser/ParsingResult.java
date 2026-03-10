package com.example.llamabench.infrastructure.parser;

import com.example.llamabench.domain.model.BenchmarkRun;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of parsing a JSON file.
 */
public class ParsingResult {

    private final List<BenchmarkRun> runs = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private String errorMessage;
    private boolean success = false;
    private int partialCount = 0;

    public static ParsingResult success(List<BenchmarkRun> runs) {
        ParsingResult result = new ParsingResult();
        result.success = true;
        result.runs.addAll(runs);
        return result;
    }

    public static ParsingResult failure(String errorMessage) {
        ParsingResult result = new ParsingResult();
        result.errorMessage = errorMessage;
        return result;
    }

    public static ParsingResult partial(List<BenchmarkRun> runs, List<String> warnings) {
        ParsingResult result = new ParsingResult();
        result.success = true;
        result.partialCount = 1;
        result.runs.addAll(runs);
        result.warnings.addAll(warnings);
        return result;
    }

    public boolean isSuccess() {
        return success;
    }

    public List<BenchmarkRun> getRuns() {
        return new ArrayList<>(runs);
    }

    public List<String> getWarnings() {
        return new ArrayList<>(warnings);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean hasErrors() {
        return !success || errorMessage != null;
    }

    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    public int getRunCount() {
        return runs.size();
    }
}
