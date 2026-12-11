package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Baseline / direct method: Standard Insertion Sort.
 *
 * <p>Properties:
 * <ul>
 *   <li>Stable: Yes (uses strict {@code >} when shifting).</li>
 *   <li>Time: O(n) best case (already sorted), O(n^2) average and worst case.</li>
 *   <li>Space: O(1) auxiliary space.</li>
 *   <li>Role: Correctness reference on small inputs and best-case baseline on sorted data.</li>
 * </ul>
 * </p>
 */
public final class InsertionSort implements SortAlgorithm {
    @Override
    public String name() {
        return "InsertionSort";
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
        for (int i = 1; i < arr.length; i++) {
            SortableRecord key = arr[i];
            int j = i - 1;
            while (j >= 0 && cmp.compare(arr[j], key) > 0) {
                arr[j + 1] = arr[j];
                metrics.incrementMoves();
                j--;
            }
            if (j + 1 != i) {
                arr[j + 1] = key;
                metrics.incrementMoves();
            }
        }
        metrics.setElapsedNanos(System.nanoTime() - startNanos);

        return new SortResult(name(), isStable(), arr, metrics);
    }
}
