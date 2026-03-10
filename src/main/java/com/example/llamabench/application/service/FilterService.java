package com.example.llamabench.application.service;

import com.example.llamabench.application.dto.ChartPointDto;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Service for filtering benchmark data.
 */
@ApplicationScoped
public class FilterService {

    /**
     * Apply all filters to a list of chart points.
     */
    public List<ChartPointDto> applyFilters(
            List<ChartPointDto> points,
            Set<String> selectedModels,
            Set<String> selectedQuantizations,
            Set<Integer> selectedContextSizes,
            Set<Integer> selectedBatchSizes,
            Set<Integer> selectedUbatchSizes,
            Set<Boolean> selectedFlashAttentions,
            Set<String> selectedSourceFiles) {

        if (points == null || points.isEmpty()) {
            return Collections.emptyList();
        }

        List<ChartPointDto> filtered = points;

        // Apply model filter
        if (selectedModels != null && !selectedModels.isEmpty()) {
            final Set<String> models = selectedModels;
            filtered = filtered.stream()
                    .filter(p -> p.modelName() != null && models.contains(p.modelName()))
                    .collect(Collectors.toList());
        }

        // Apply quantization filter
        if (selectedQuantizations != null && !selectedQuantizations.isEmpty()) {
            final Set<String> quants = selectedQuantizations;
            filtered = filtered.stream()
                    .filter(p -> p.quantization() != null && quants.contains(p.quantization()))
                    .collect(Collectors.toList());
        }

        // Apply context size filter
        if (selectedContextSizes != null && !selectedContextSizes.isEmpty()) {
            final Set<Integer> contexts = selectedContextSizes;
            filtered = filtered.stream()
                    .filter(p -> p.contextSize() != null && contexts.contains(p.contextSize()))
                    .collect(Collectors.toList());
        }

        // Apply batch size filter
        if (selectedBatchSizes != null && !selectedBatchSizes.isEmpty()) {
            final Set<Integer> batches = selectedBatchSizes;
            filtered = filtered.stream()
                    .filter(p -> p.batchSize() != null && batches.contains(p.batchSize()))
                    .collect(Collectors.toList());
        }

        // Apply ubatch size filter
        if (selectedUbatchSizes != null && !selectedUbatchSizes.isEmpty()) {
            final Set<Integer> ubatches = selectedUbatchSizes;
            filtered = filtered.stream()
                    .filter(p -> p.ubatchSize() != null && ubatches.contains(p.ubatchSize()))
                    .collect(Collectors.toList());
        }

        // Apply flash attention filter
        if (selectedFlashAttentions != null && !selectedFlashAttentions.isEmpty()) {
            final Set<Boolean> fas = selectedFlashAttentions;
            filtered = filtered.stream()
                    .filter(p -> p.flashAttention() != null && fas.contains(p.flashAttention()))
                    .collect(Collectors.toList());
        }

        // Apply source file filter
        if (selectedSourceFiles != null && !selectedSourceFiles.isEmpty()) {
            final Set<String> files = selectedSourceFiles;
            filtered = filtered.stream()
                    .filter(p -> p.sourceFile() != null && files.contains(p.sourceFile()))
                    .collect(Collectors.toList());
        }

        return filtered;
    }

    /**
     * Check if any filters are active.
     */
    public boolean hasActiveFilters(
            Set<String> selectedModels,
            Set<String> selectedQuantizations,
            Set<Integer> selectedContextSizes,
            Set<Integer> selectedBatchSizes,
            Set<Integer> selectedUbatchSizes,
            Set<Boolean> selectedFlashAttentions,
            Set<String> selectedSourceFiles) {

        return (selectedModels != null && !selectedModels.isEmpty()) ||
                (selectedQuantizations != null && !selectedQuantizations.isEmpty()) ||
                (selectedContextSizes != null && !selectedContextSizes.isEmpty()) ||
                (selectedBatchSizes != null && !selectedBatchSizes.isEmpty()) ||
                (selectedUbatchSizes != null && !selectedUbatchSizes.isEmpty()) ||
                (selectedFlashAttentions != null && !selectedFlashAttentions.isEmpty()) ||
                (selectedSourceFiles != null && !selectedSourceFiles.isEmpty());
    }

    /**
     * Get filter summary text.
     */
    public String getFilterSummary(
            Set<String> selectedModels,
            Set<String> selectedQuantizations,
            Set<Integer> selectedContextSizes) {

        List<String> parts = new ArrayList<>();

        if (selectedModels != null && !selectedModels.isEmpty()) {
            parts.add(selectedModels.size() + " model(s)");
        }
        if (selectedQuantizations != null && !selectedQuantizations.isEmpty()) {
            parts.add(selectedQuantizations.size() + " quantization(s)");
        }
        if (selectedContextSizes != null && !selectedContextSizes.isEmpty()) {
            parts.add(selectedContextSizes.size() + " context size(s)");
        }

        if (parts.isEmpty()) {
            return "No filters applied";
        }

        return String.join(", ", parts);
    }

    /**
     * Create a default filter state with all options selected.
     */
    public FilterState createDefaultFilterState() {
        return new FilterState(
                null, // All models
                null, // All quantizations
                null, // All context sizes
                null, // All batch sizes
                null, // All ubatch sizes
                null, // All flash attention values
                null  // All source files
        );
    }

    /**
     * Record representing the current filter state.
     */
    public record FilterState(
            Set<String> selectedModels,
            Set<String> selectedQuantizations,
            Set<Integer> selectedContextSizes,
            Set<Integer> selectedBatchSizes,
            Set<Integer> selectedUbatchSizes,
            Set<Boolean> selectedFlashAttentions,
            Set<String> selectedSourceFiles
    ) {}
}
