package com.dsa2.sorting.benchmark;

import com.dsa2.sorting.data.InputDistribution;

import java.util.List;

/**
 * Configuration for reproducible benchmark sweeps.
 */
public final class BenchmarkConfig {
    private final int[] sizes;
    private final int warmupRuns;
    private final int measuredRuns;
    private final long seed;
    private final int insertionSortUnsortedMaxN;
    private final List<InputDistribution> distributions;

    public BenchmarkConfig(int[] sizes, int warmupRuns, int measuredRuns, long seed,
                           int insertionSortUnsortedMaxN, List<InputDistribution> distributions) {
        this.sizes = sizes.clone();
        this.warmupRuns = warmupRuns;
        this.measuredRuns = measuredRuns;
        this.seed = seed;
        this.insertionSortUnsortedMaxN = insertionSortUnsortedMaxN;
        this.distributions = List.copyOf(distributions);
    }

    public static BenchmarkConfig defaultConfig() {
        return new BenchmarkConfig(
                new int[]{250, 1000, 4000, 16000},
                2,
                7,
                2026140L,
                1000,
                List.of(InputDistribution.values())
        );
    }

    public int[] getSizes() {
        return sizes.clone();
    }

    public int getWarmupRuns() {
        return warmupRuns;
    }

    public int getMeasuredRuns() {
        return measuredRuns;
    }

    public long getSeed() {
        return seed;
    }

    public int getInsertionSortUnsortedMaxN() {
        return insertionSortUnsortedMaxN;
    }

    public List<InputDistribution> getDistributions() {
        return distributions;
    }
}
