package com.example.llamabench.application.service;

import com.example.llamabench.domain.model.BenchmarkFile;
import com.example.llamabench.domain.model.BenchmarkRun;
import com.example.llamabench.infrastructure.parser.LlamaBenchJsonParser;
import com.example.llamabench.infrastructure.parser.ParsingResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for importing benchmark files.
 */
@ApplicationScoped
public class BenchmarkImportService {

    private static final Logger LOG = LoggerFactory.getLogger(BenchmarkImportService.class);

    private final LlamaBenchJsonParser parser;

    public BenchmarkImportService() {
        this.parser = new LlamaBenchJsonParser();
    }

    /**
     * Import a single JSON file.
     */
    public BenchmarkFile importFile(String fileName, String content) {
        LOG.info("Importing file: {}", fileName);

        String fileId = UUID.randomUUID().toString();
        Instant uploadedAt = Instant.now();

        ParsingResult result = parser.parse(content);

        List<BenchmarkRun> runs;
        BenchmarkFile.ImportStatus status;
        String errorMessage;

        if (result.hasErrors()) {
            runs = Collections.emptyList();
            status = BenchmarkFile.ImportStatus.FAILED;
            errorMessage = result.getErrorMessage();
            LOG.error("Failed to import {}: {}", fileName, errorMessage);
        } else if (result.hasWarnings()) {
            runs = result.getRuns();
            status = BenchmarkFile.ImportStatus.PARTIAL_SUCCESS;
            errorMessage = String.join("; ", result.getWarnings());
            LOG.warn("Partially imported {} with warnings: {}", fileName, errorMessage);
        } else {
            runs = result.getRuns();
            status = BenchmarkFile.ImportStatus.SUCCESS;
            errorMessage = null;
            LOG.info("Successfully imported {} with {} runs", fileName, runs.size());
        }

        return BenchmarkFile.builder()
                .id(fileId)
                .originalFileName(fileName)
                .uploadedAt(uploadedAt)
                .rawContent(content)
                .parsedRuns(runs)
                .importStatus(status)
                .errorMessage(errorMessage)
                .build();
    }

    /**
     * Import multiple JSON files.
     */
    public List<BenchmarkFile> importFiles(Map<String, String> fileContents) {
        return fileContents.entrySet().stream()
                .map(entry -> importFile(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * Get all runs from a list of imported files.
     */
    public List<BenchmarkRun> getAllRuns(List<BenchmarkFile> files) {
        return files.stream()
                .filter(file -> file.importStatus() != BenchmarkFile.ImportStatus.FAILED)
                .flatMap(file -> file.parsedRuns().stream())
                .collect(Collectors.toList());
    }

    /**
     * Get summary information about imported files.
     */
    public ImportSummary getImportSummary(List<BenchmarkFile> files) {
        int totalFiles = files.size();
        long successfulImports = files.stream()
                .filter(f -> f.importStatus() == BenchmarkFile.ImportStatus.SUCCESS)
                .count();
        long partialImports = files.stream()
                .filter(f -> f.importStatus() == BenchmarkFile.ImportStatus.PARTIAL_SUCCESS)
                .count();
        long failedImports = files.stream()
                .filter(f -> f.importStatus() == BenchmarkFile.ImportStatus.FAILED)
                .count();
        long totalRuns = files.stream()
                .flatMap(f -> f.parsedRuns().stream())
                .count();
        int totalSamples = files.stream()
                .mapToInt(BenchmarkFile::getTotalSampleCount)
                .sum();

        return new ImportSummary(totalFiles, (int) successfulImports, (int) partialImports, (int) failedImports, (int) totalRuns, totalSamples);
    }

    /**
     * Record of import summary statistics.
     */
    public record ImportSummary(
            int totalFiles,
            int successfulImports,
            int partialImports,
            int failedImports,
            int totalRuns,
            int totalSamples
    ) {}
}
