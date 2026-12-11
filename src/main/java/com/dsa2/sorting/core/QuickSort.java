package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Primary Algorithm 2: Deterministic Median-of-Three Quicksort (Hoare partition).
 *
 * <p>Pivot Policy: Deterministic median of {@code arr[low]}, {@code arr[mid]}, and
 * {@code arr[high]}. Tail-call elimination on the larger partition bounds recursion
 * stack depth to O(log n) even on adversarial O(n^2)-time inputs.</p>
 *
 * <p>Properties:
 * <ul>
 *   <li>Stable: No.</li>
 *   <li>Time: O(n log n) average, O(n^2) worst case (e.g. median-of-three killer).</li>
 *   <li>Space: O(log n) auxiliary stack space, O(1) heap allocations.</li>
 * </ul>
 * </p>
 */
public final class QuickSort implements SortAlgorithm {
    @Override
    public String name() {
        return "QuickSort";
    }

    @Override
    public boolean isStable() {
        return false;
    }

    @Override
    public SortResult sort(SortableRecord[] input) {
        SortableRecord[] arr = SortAlgorithm.validateAndCopy(input);
        InstrumentationMetrics metrics = new InstrumentationMetrics();
        InstrumentedComparator cmp = new InstrumentedComparator(metrics);

        long startNanos = System.nanoTime();
        if (arr.length > 1) {
            quicksort(arr, 0, arr.length - 1, cmp, metrics);
        }
        metrics.setElapsedNanos(System.nanoTime() - startNanos);

        return new SortResult(name(), isStable(), arr, metrics);
    }

    private static void quicksort(SortableRecord[] arr, int low, int high,
                                  InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        while (low < high) {
            if (high - low == 1) {
                if (cmp.compare(arr[low], arr[high]) > 0) {
                    swap(arr, low, high, metrics);
                }
                return;
            }
            int split = hoareMedianOfThreePartition(arr, low, high, cmp, metrics);
            // Recurse on smaller side first, iterate on larger side to bound stack to O(log n)
            if (split - low < high - (split + 1)) {
                quicksort(arr, low, split, cmp, metrics);
                low = split + 1;
            } else {
                quicksort(arr, split + 1, high, cmp, metrics);
                high = split;
            }
        }
    }

    private static int hoareMedianOfThreePartition(SortableRecord[] arr, int low, int high,
                                                   InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        int mid = low + ((high - low) >>> 1);
        // Sort (low, mid, high) to place median at mid
        if (cmp.compare(arr[low], arr[mid]) > 0) {
            swap(arr, low, mid, metrics);
        }
        if (cmp.compare(arr[low], arr[high]) > 0) {
            swap(arr, low, high, metrics);
        }
        if (cmp.compare(arr[mid], arr[high]) > 0) {
            swap(arr, mid, high, metrics);
        }

        SortableRecord pivot = arr[mid];
        int i = low - 1;
        int j = high + 1;

        while (true) {
            do {
                i++;
            } while (cmp.compare(arr[i], pivot) < 0);

            do {
                j--;
            } while (cmp.compare(arr[j], pivot) > 0);

            if (i >= j) {
                return j;
            }
            swap(arr, i, j, metrics);
        }
    }

    private static void swap(SortableRecord[] arr, int i, int j, InstrumentationMetrics metrics) {
        if (i == j) {
            return;
        }
        SortableRecord tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
        metrics.incrementSwaps();
        metrics.addMoves(3);
    }
}
