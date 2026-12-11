package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Primary Algorithm 1: Top-Down Merge Sort with a single pre-allocated scratch buffer.
 *
 * <p>Properties:
 * <ul>
 *   <li>Stable: Yes (takes from left subarray on ties: {@code cmp <= 0}).</li>
 *   <li>Time: Theta(n log n) comparisons in best, average, and worst cases.</li>
 *   <li>Space: O(n) auxiliary space (1 buffer allocation of length n).</li>
 * </ul>
 * </p>
 */
public final class MergeSort implements SortAlgorithm {
    private static final int BYTES_PER_OBJECT_REF = 8;

    @Override
    public String name() {
        return "MergeSort";
    }

    @Override
    public boolean isStable() {
        return true;
    }

    @Override
    public SortResult sort(SortableRecord[] input) {
        SortableRecord[] arr = SortAlgorithm.validateAndCopy(input);
        InstrumentationMetrics metrics = new InstrumentationMetrics();
        InstrumentedComparator cmp = new InstrumentedComparator(metrics);

        long startNanos = System.nanoTime();
        if (arr.length > 1) {
            SortableRecord[] scratch = new SortableRecord[arr.length];
            metrics.recordAuxiliaryAllocation(arr.length, BYTES_PER_OBJECT_REF);
            sortRange(arr, scratch, 0, arr.length - 1, cmp, metrics);
        }
        metrics.setElapsedNanos(System.nanoTime() - startNanos);

        return new SortResult(name(), isStable(), arr, metrics);
    }

    private static void sortRange(SortableRecord[] arr, SortableRecord[] scratch,
                                  int left, int right,
                                  InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        if (left >= right) {
            return;
        }
        int mid = left + ((right - left) >>> 1);
        sortRange(arr, scratch, left, mid, cmp, metrics);
        sortRange(arr, scratch, mid + 1, right, cmp, metrics);

        // Skip merge when the two halves are already ordered
        if (cmp.compare(arr[mid], arr[mid + 1]) <= 0) {
            return;
        }
        MergeHelper.merge(arr, scratch, left, mid, right, cmp, metrics);
    }
}
