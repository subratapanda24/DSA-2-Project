package com.dsa2.sorting.model;

/**
 * Immutable output bundle produced by executing a {@link com.dsa2.sorting.core.SortAlgorithm}.
 */
public final class SortResult {
    private final String algorithmName;
    private final boolean stable;
    private final SortableRecord[] sortedRecords;
    private final InstrumentationMetrics metrics;

    public SortResult(String algorithmName, boolean stable,
                      SortableRecord[] sortedRecords, InstrumentationMetrics metrics) {
        this.algorithmName = algorithmName;
        this.stable = stable;
        this.sortedRecords = sortedRecords;
        this.metrics = metrics;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public boolean isStable() {
        return stable;
    }

    public SortableRecord[] getSortedRecords() {
        return sortedRecords;
    }

    public InstrumentationMetrics getMetrics() {
        return metrics;
    }
}
