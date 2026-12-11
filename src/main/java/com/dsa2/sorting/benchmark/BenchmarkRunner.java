package com.dsa2.sorting.benchmark;

import com.dsa2.sorting.core.SortAlgorithm;
import com.dsa2.sorting.data.DatasetGenerator;
import com.dsa2.sorting.data.InputDistribution;
import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;
import com.dsa2.sorting.validation.SortValidator;
import com.dsa2.sorting.validation.ValidationReport;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Executes controlled warmup + repeated benchmark trials across all configured
 * algorithms, distributions, and input sizes, outputting raw CSV measurements
 * and a markdown summary table.
 */
public final class BenchmarkRunner {
    private final List<SortAlgorithm> algorithms;
    private final BenchmarkConfig config;

    public BenchmarkRunner(List<SortAlgorithm> algorithms, BenchmarkConfig config) {
        this.algorithms = List.copyOf(algorithms);
        this.config = config;
    }

    public void runAndExport(Path rawCsvPath, Path summaryMarkdownPath) throws IOException {
        Files.createDirectories(rawCsvPath.getParent());
        Files.createDirectories(summaryMarkdownPath.getParent());

        List<String> summaryRows = new ArrayList<>();
        try (BufferedWriter csv = Files.newBufferedWriter(rawCsvPath, StandardCharsets.UTF_8)) {
            csv.write("distribution,size,algorithm,run_index,elapsed_ms,comparisons,char_comparisons,moves,swaps,aux_allocs,aux_bytes,correctness");
            csv.newLine();

            for (InputDistribution dist : config.getDistributions()) {
                for (int size : config.getSizes()) {
                    System.out.printf("\n[%s · n=%,d] running %d algorithms%n", dist.name(), size, algorithms.size());
                    SortableRecord[] baseInput = DatasetGenerator.generate(dist, size, config.getSeed() + size);
                    SortableRecord[] snapshot = baseInput.clone();

                    for (SortAlgorithm algo : algorithms) {
                        if ("InsertionSort".equals(algo.name())
                                && dist != InputDistribution.SORTED
                                && size > config.getInsertionSortUnsortedMaxN()) {
                            System.out.printf("  %-19s skipped (quadratic baseline at this size)%n", algo.name());
                            summaryRows.add(String.format(Locale.ROOT,
                                    "| %s | %d | %s | SKIPPED (O(n^2)) | - | - | - | - | - | - |",
                                    dist.name(), size, algo.name()));
                            continue;
                        }

                        // Warmup runs for JIT stabilization
                        for (int w = 0; w < config.getWarmupRuns(); w++) {
                            algo.sort(baseInput);
                        }

                        double[] runMillis = new double[config.getMeasuredRuns()];
                        InstrumentationMetrics lastMetrics = null;
                        boolean allValid = true;

                        for (int r = 0; r < config.getMeasuredRuns(); r++) {
                            SortResult result = algo.sort(baseInput);
                            ValidationReport report = SortValidator.validate(snapshot, baseInput, result);
                            if (!report.isPassed()) {
                                allValid = false;
                            }
                            lastMetrics = result.getMetrics();
                            runMillis[r] = lastMetrics.getElapsedMillis();

                            csv.write(String.format(Locale.ROOT,
                                    "%s,%d,%s,%d,%.4f,%d,%d,%d,%d,%d,%d,%s",
                                    dist.name(), size, algo.name(), r + 1,
                                    lastMetrics.getElapsedMillis(),
                                    lastMetrics.getComparisons(),
                                    lastMetrics.getCharComparisons(),
                                    lastMetrics.getMoves(),
                                    lastMetrics.getSwaps(),
                                    lastMetrics.getAuxiliaryAllocations(),
                                    lastMetrics.getAuxiliaryBytesEstimated(),
                                    report.isPassed() ? "PASS" : "FAIL"));
                            csv.newLine();
                        }

                        StatisticsSummary stats = StatisticsSummary.compute(runMillis);
                        csv.flush();
                        System.out.printf("  %-19s median %9.3f ms  %s%n", algo.name(), stats.getMedian(), allValid ? "PASS" : "FAIL");
                        summaryRows.add(String.format(Locale.ROOT,
                                "| %s | %d | %s | %.3f ms | %.3f ms | %.3f ms | %,d | %,d | %,d | %s |",
                                dist.name(), size, algo.name(),
                                stats.getMedian(), stats.getMean(), stats.getP95(),
                                lastMetrics.getComparisons(),
                                lastMetrics.getCharComparisons(),
                                lastMetrics.getMoves(),
                                allValid ? "PASS" : "FAIL"));
                    }
                }
            }
        }

        writeSummaryMarkdown(summaryMarkdownPath, summaryRows);
    }

    private void writeSummaryMarkdown(Path path, List<String> summaryRows) throws IOException {
        try (BufferedWriter md = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            md.write("# Benchmark Results Summary\n\n");
            md.write("## Hardware & Software Environment\n\n");
            md.write("- **Timestamp (UTC)**: " + Instant.now() + "\n");
            md.write("- **OS / Arch**: " + System.getProperty("os.name") + " " + System.getProperty("os.version")
                    + " (" + System.getProperty("os.arch") + ")\n");
            md.write("- **Java**: " + System.getProperty("java.version") + " (" + System.getProperty("java.vm.name") + ")\n");
            md.write("- **Available Processors**: " + Runtime.getRuntime().availableProcessors() + "\n");
            md.write("- **Max JVM Heap**: " + (Runtime.getRuntime().maxMemory() / (1024 * 1024)) + " MiB\n");
            md.write("- **Protocol**: " + config.getWarmupRuns() + " warmup runs + "
                    + config.getMeasuredRuns() + " measured runs per cell, seed `" + config.getSeed() + "`\n\n");

            md.write("## Summary Table\n\n");
            md.write("| Distribution | n | Algorithm | Median | Mean | p95 | Comparisons | Char Comparisons | Moves | Status |\n");
            md.write("|---|---:|---|---:|---:|---:|---:|---:|---:|---|\n");
            for (String row : summaryRows) {
                md.write(row);
                md.newLine();
            }
        }
    }
}
