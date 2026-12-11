package com.dsa2.sorting.benchmark;

import com.dsa2.sorting.core.HeapSort;
import com.dsa2.sorting.core.InsertionSort;
import com.dsa2.sorting.core.MergeSort;
import com.dsa2.sorting.core.NaturalMergeSort;
import com.dsa2.sorting.core.QuickSort;
import com.dsa2.sorting.core.SortAlgorithm;
import com.dsa2.sorting.data.DatasetGenerator;
import com.dsa2.sorting.data.DatasetIO;
import com.dsa2.sorting.data.InputDistribution;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;
import com.dsa2.sorting.validation.SortValidator;
import com.dsa2.sorting.validation.ValidationReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * CLI entrypoint for running demos, exporting reproducible test cases,
 * validating correctness invariants, and executing benchmarks.
 */
public final class Main {
    private static final List<SortAlgorithm> ALGORITHMS = List.of(
            new InsertionSort(),
            new MergeSort(),
            new QuickSort(),
            new HeapSort(),
            new NaturalMergeSort()
    );

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        String mode = args.length == 0 ? "--all" : args[0];
        switch (mode) {
            case "--demo" -> runHandWorkedDemo();
            case "--export-tests" -> exportTestDatasets(Path.of("testdata"));
            case "--validate" -> validateAll();
            case "--benchmark" -> runBenchmarks();
            case "--all" -> {
                runHandWorkedDemo();
                exportTestDatasets(Path.of("testdata"));
                validateAll();
                runBenchmarks();
            }
            default -> {
                System.err.println("Unknown option: " + mode);
                System.err.println("Usage: Main [--demo | --export-tests | --validate | --benchmark | --all]");
                System.exit(1);
            }
        }
    }

    private static void runHandWorkedDemo() {
        heading("LIVE SORT DEMO", "8 records · shared key prefix · duplicate keys");
        SortableRecord[] sample = new SortableRecord[]{
                new SortableRecord(0, "PREFIX_000_DELTA", "first-delta"),
                new SortableRecord(1, "PREFIX_000_ALPHA", "first-alpha"),
                new SortableRecord(2, "PREFIX_000_CHARLIE", "first-charlie"),
                new SortableRecord(3, "PREFIX_000_ALPHA", "second-alpha"),
                new SortableRecord(4, "PREFIX_000_BRAVO", "first-bravo"),
                new SortableRecord(5, "PREFIX_000_ALPHA", "third-alpha"),
                new SortableRecord(6, "PREFIX_000_ECHO", "first-echo"),
                new SortableRecord(7, "PREFIX_000_BRAVO", "second-bravo")
        };
        SortableRecord[] snapshot = sample.clone();

        System.out.println("INPUT RECORDS  (#  key suffix       payload)");
        for (SortableRecord r : sample) {
            System.out.printf("  %d  %-16s %s%n", r.getId(), r.getKey().substring(r.getKey().lastIndexOf('_') + 1), r.getPayload());
        }
        System.out.println("\nHOW EACH ALGORITHM DID");
        SortResult firstResult = null;
        for (SortAlgorithm algo : ALGORITHMS) {
            SortResult result = algo.sort(sample);
            if (firstResult == null) firstResult = result;
            ValidationReport report = SortValidator.validate(snapshot, sample, result);
            var m = result.getMetrics();
            System.out.printf("\n%s  ·  %s  ·  %s%n", algo.name(),
                    algo.isStable() ? "STABLE" : "UNSTABLE", report.isPassed() ? "PASS" : "FAIL");
            System.out.printf("  Time: %.3f ms%n", m.getElapsedMillis());
            System.out.printf("  Record comparisons: %,d%n", m.getComparisons());
            System.out.printf("  Key characters inspected: %,d%n", m.getCharComparisons());
            System.out.printf("  Record moves: %,d%n", m.getMoves());
            System.out.println("  Order of duplicate keys: " + equalKeyOrder(result.getSortedRecords()));
        }
        System.out.println("\nSORTED OUTPUT  (#  key suffix       payload)");
        for (SortableRecord r : firstResult.getSortedRecords()) {
            System.out.printf("  %d  %-16s %s%n", r.getId(), r.getKey().substring(r.getKey().lastIndexOf('_') + 1), r.getPayload());
        }
        System.out.println("\nWhat to point out: comparisons count record-to-record checks; character comparisons count key characters examined.");
        System.out.println("The three ALPHA records remain in original ID order for stable algorithms.\n");
    }

    private static String equalKeyOrder(SortableRecord[] records) {
        Map<String, List<Long>> idsByKey = new LinkedHashMap<>();
        for (SortableRecord record : records) {
            idsByKey.computeIfAbsent(record.getKey(), ignored -> new java.util.ArrayList<>()).add(record.getId());
        }
        StringBuilder order = new StringBuilder();
        for (Map.Entry<String, List<Long>> entry : idsByKey.entrySet()) {
            if (entry.getValue().size() < 2) continue;
            if (order.length() > 0) order.append("  |  ");
            String key = entry.getKey();
            order.append(key.substring(key.lastIndexOf('_') + 1)).append(" IDs=").append(entry.getValue());
        }
        return order.length() == 0 ? "no duplicate keys" : order.toString();
    }

    private static void exportTestDatasets(Path dir) throws IOException {
        Files.createDirectories(dir);

        SortableRecord[] smallNormal = DatasetGenerator.generate(InputDistribution.RANDOM, 16, 42L);
        DatasetIO.writeTsv(dir.resolve("small_normal.tsv"), smallNormal);
        SortableRecord[] expected = smallNormal.clone();
        Arrays.sort(expected);
        DatasetIO.writeTsv(dir.resolve("small_normal_expected.tsv"), expected);

        DatasetIO.writeTsv(dir.resolve("boundary_empty.tsv"), new SortableRecord[0]);
        DatasetIO.writeTsv(dir.resolve("boundary_single.tsv"),
                DatasetGenerator.generate(InputDistribution.RANDOM, 1, 7L));
        DatasetIO.writeTsv(dir.resolve("adversarial_many_equal.tsv"),
                DatasetGenerator.generate(InputDistribution.MANY_EQUAL_KEYS, 32, 99L));
        DatasetIO.writeTsv(dir.resolve("adversarial_reverse.tsv"),
                DatasetGenerator.generate(InputDistribution.REVERSE_SORTED, 32, 101L));

        Files.writeString(dir.resolve("invalid_malformed.tsv"),
                "id\tkey\tpayload\n-5\tVALID_KEY\tbad-negative-id\nbad_col_only\n",
                StandardCharsets.UTF_8);

        System.out.println("Exported reproducible test datasets to " + dir.toAbsolutePath());
    }

    private static void validateAll() throws IOException {
        heading("CORRECTNESS CHECK", "6 input patterns · 6 dataset sizes · 5 algorithms");
        int failures = 0;
        int checks = 0;
        Map<InputDistribution, Integer> passesByDistribution = new LinkedHashMap<>();

        for (InputDistribution dist : InputDistribution.values()) {
            for (int size : new int[]{0, 1, 2, 15, 64, 250}) {
                SortableRecord[] input = DatasetGenerator.generate(dist, size, 12345L + size);
                SortableRecord[] snapshot = input.clone();
                for (SortAlgorithm algo : ALGORITHMS) {
                    checks++;
                    SortResult result = algo.sort(input);
                    ValidationReport report = SortValidator.validate(snapshot, input, result);
                    if (!report.isPassed()) {
                        System.err.println("FAIL [" + dist + ", n=" + size + "]: " + report);
                        failures++;
                    } else {
                        passesByDistribution.merge(dist, 1, Integer::sum);
                    }
                }
            }
        }

        // Validate against exported expected file
        Path smallPath = Path.of("testdata/small_normal.tsv");
        Path expectedPath = Path.of("testdata/small_normal_expected.tsv");
        if (Files.exists(smallPath) && Files.exists(expectedPath)) {
            SortableRecord[] input = DatasetIO.readTsv(smallPath);
            SortableRecord[] expected = DatasetIO.readTsv(expectedPath);
            for (SortAlgorithm algo : ALGORITHMS) {
                checks++;
                SortResult result = algo.sort(input);
                for (int i = 0; i < expected.length; i++) {
                    if (!expected[i].getKey().equals(result.getSortedRecords()[i].getKey())) {
                        System.err.println("FAIL [small_normal.tsv]: " + algo.name() + " mismatch at " + i);
                        failures++;
                        break;
                    }
                }
            }
        }

        System.out.println("RESULTS BY DATA PATTERN");
        for (InputDistribution dist : InputDistribution.values()) {
            int passed = passesByDistribution.getOrDefault(dist, 0);
            System.out.printf("  %-25s %s  (%d / 30 checks)%n", dist.name(), passed == 30 ? "PASS" : "CHECK", passed);
        }

        if (failures > 0) {
            throw new IllegalStateException("Validation failed with " + failures + " error(s).");
        }
        System.out.printf("\nOverall: %d checks passed. The sort output matched the correctness invariants and reference order.%n\n", checks);
    }

    private static void runBenchmarks() throws IOException {
        System.out.println("=== Running Benchmarks ===");
        BenchmarkRunner runner = new BenchmarkRunner(ALGORITHMS, BenchmarkConfig.defaultConfig());
        Path rawCsv = Path.of("results/raw_benchmarks.csv");
        Path summaryMd = Path.of("results/summary_table.md");
        runner.runAndExport(rawCsv, summaryMd);
        printBenchmarkHighlights(rawCsv);
        System.out.println("Full results were also saved to:");
        System.out.println("  Summary: " + summaryMd.toAbsolutePath());
        System.out.println("  Raw data: " + rawCsv.toAbsolutePath() + "\n");
    }

    private static void printBenchmarkHighlights(Path rawCsv) throws IOException {
        Map<String, Map<String, String[]>> byCell = new LinkedHashMap<>();
        List<String> rows = Files.readAllLines(rawCsv, StandardCharsets.UTF_8);
        int largestSize = 0;
        for (int i = 1; i < rows.size(); i++) {
            String[] cells = rows.get(i).split(",", -1);
            if (cells.length >= 12 && "PASS".equals(cells[11])) largestSize = Math.max(largestSize, Integer.parseInt(cells[1]));
        }
        for (int i = 1; i < rows.size(); i++) {
            String[] cells = rows.get(i).split(",", -1);
            if (cells.length >= 12 && Integer.parseInt(cells[1]) == largestSize && "PASS".equals(cells[11])) {
                byCell.computeIfAbsent(cells[0], ignored -> new LinkedHashMap<>()).putIfAbsent(cells[2], cells);
            }
        }
        heading("BENCHMARK AT A GLANCE", "Median time and comparison counts at the largest dataset (n = " + largestSize + ")");
        System.out.printf("%-23s %-19s %12s %16s %16s%n", "Input pattern", "Algorithm", "Median (ms)", "Comparisons", "Char comparisons");
        line(92);
        for (InputDistribution dist : InputDistribution.values()) {
            Map<String, String[]> group = byCell.getOrDefault(dist.name(), Map.of());
            if (group.isEmpty()) continue;
            for (String[] cells : group.values()) {
                double[] times = new double[0];
                // Measurements for a cell are consecutive rows in the CSV; gather them by key.
                List<Double> samples = new ArrayList<>();
                for (int i = 1; i < rows.size(); i++) {
                    String[] trial = rows.get(i).split(",", -1);
                    if (trial.length >= 12 && trial[0].equals(dist.name()) && trial[1].equals(Integer.toString(largestSize))
                            && trial[2].equals(cells[2]) && "PASS".equals(trial[11])) samples.add(Double.parseDouble(trial[4]));
                }
                times = new double[samples.size()];
                for (int i = 0; i < times.length; i++) times[i] = samples.get(i);
                double median = StatisticsSummary.compute(times).getMedian();
                System.out.printf("%-23s %-19s %12.3f %,16s %,16s%n", dist.name(), cells[2], median, cells[5], cells[6]);
            }
        }
        System.out.println("\nReading this table: lower median time and fewer key-character comparisons indicate less work for this dataset.");
        System.out.println("Insertion Sort is omitted for large unsorted inputs because its quadratic growth makes the run impractical.\n");
    }

    private static void heading(String title, String subtitle) {
        System.out.println("\n" + "=".repeat(78));
        System.out.println("  " + title);
        System.out.println("  " + subtitle);
        System.out.println("=".repeat(78));
    }

    private static void line(int width) { System.out.println("-".repeat(width)); }
}
