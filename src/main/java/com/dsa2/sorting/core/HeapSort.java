package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Primary Algorithm 3: In-place Heap Sort (bottom-up heapify + sift-down).
 *
 * <p>Properties:
 * <ul>
 *   <li>Stable: No.</li>
 *   <li>Time: Theta(n log n) worst/average/best (except all-equal keys).</li>
 *   <li>Space: O(1) auxiliary space.</li>
 * </ul>
 * </p>
 */
public final class HeapSort implements SortAlgorithm {
    @Override
    public String name() {
        return "HeapSort";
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
        int n = arr.length;
        // Bottom-up Floyd heap construction
        for (int i = (n >>> 1) - 1; i >= 0; i--) {
            siftDown(arr, i, n, cmp, metrics);
        }
        // Extract max one by one
        for (int end = n - 1; end > 0; end--) {
            swap(arr, 0, end, metrics);
            siftDown(arr, 0, end, cmp, metrics);
        }
        metrics.setElapsedNanos(System.nanoTime() - startNanos);

        return new SortResult(name(), isStable(), arr, metrics);
    }

    private static void siftDown(SortableRecord[] arr, int root, int heapSize,
                                 InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        int current = root;
        while (true) {
            int left = (current << 1) + 1;
            if (left >= heapSize) {
                break;
            }
            int largest = left;
            int right = left + 1;
            if (right < heapSize && cmp.compare(arr[right], arr[left]) > 0) {
                largest = right;
            }
            if (cmp.compare(arr[largest], arr[current]) <= 0) {
                break;
            }
            swap(arr, current, largest, metrics);
            current = largest;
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
