package com.dsa2.sorting.benchmark;

import java.util.Arrays;

/**
 * Summary statistics over repeated benchmark timing runs.
 */
public final class StatisticsSummary {
    private final double min;
    private final double median;
    private final double mean;
    private final double p95;
    private final double max;
    private final double stddev;

    private StatisticsSummary(double min, double median, double mean, double p95, double max, double stddev) {
        this.min = min;
        this.median = median;
        this.mean = mean;
        this.p95 = p95;
        this.max = max;
        this.stddev = stddev;
    }

    public static StatisticsSummary compute(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Values must not be empty");
        }
        double[] sorted = values.clone();
        Arrays.sort(sorted);

        double sum = 0.0;
        for (double v : sorted) {
            sum += v;
        }
        double mean = sum / sorted.length;

        double sqDiff = 0.0;
        for (double v : sorted) {
            double d = v - mean;
            sqDiff += d * d;
        }
        double stddev = sorted.length > 1 ? Math.sqrt(sqDiff / (sorted.length - 1)) : 0.0;

        double median;
        int n = sorted.length;
        if (n % 2 == 1) {
            median = sorted[n / 2];
        } else {
            median = (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0;
        }

        int p95Idx = Math.min(n - 1, (int) Math.ceil(0.95 * n) - 1);
        return new StatisticsSummary(sorted[0], median, mean, sorted[p95Idx], sorted[n - 1], stddev);
    }

    public double getMin() {
        return min;
    }

    public double getMedian() {
        return median;
    }

    public double getMean() {
        return mean;
    }

    public double getP95() {
        return p95;
    }

    public double getMax() {
        return max;
    }

    public double getStddev() {
        return stddev;
    }
}
