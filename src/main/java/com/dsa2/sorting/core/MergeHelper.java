package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Shared merge utility for merge-based sorting algorithms, ensuring consistent
 * stability and instrumentation accounting across {@link MergeSort} and
 * {@link NaturalMergeSort}.
 */
final class MergeHelper {
    private MergeHelper() {
    }

    static void merge(SortableRecord[] arr, SortableRecord[] scratch,
                      int left, int mid, int right,
                      InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        int len = right - left + 1;
        System.arraycopy(arr, left, scratch, left, len);
        metrics.addMoves(len);

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (cmp.compare(scratch[i], scratch[j]) <= 0) {
                arr[k++] = scratch[i++];
            } else {
                arr[k++] = scratch[j++];
            }
            metrics.incrementMoves();
        }
        while (i <= mid) {
            arr[k++] = scratch[i++];
            metrics.incrementMoves();
        }
        while (j <= right) {
            arr[k++] = scratch[j++];
            metrics.incrementMoves();
        }
    }
}
