package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Comparator wrapper that records both record-level comparisons and
 * character-level comparisons executed during lexicographical key ordering.
 */
public final class InstrumentedComparator {
    private final InstrumentationMetrics metrics;

    public InstrumentedComparator(InstrumentationMetrics metrics) {
        this.metrics = metrics;
    }

    /**
     * Compares two records by key, matching {@link String#compareTo(String)} semantics
     * while accounting for every character comparison performed.
     */
    public int compare(SortableRecord a, SortableRecord b) {
        metrics.incrementComparisons();
        String ka = a.getKey();
        String kb = b.getKey();
        int lenA = ka.length();
        int lenB = kb.length();
        int limit = Math.min(lenA, lenB);

        for (int i = 0; i < limit; i++) {
            metrics.addCharComparisons(1);
            char ca = ka.charAt(i);
            char cb = kb.charAt(i);
            if (ca != cb) {
                return ca - cb;
            }
        }
        return lenA - lenB;
    }
}
