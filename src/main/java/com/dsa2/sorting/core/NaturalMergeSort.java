package com.dsa2.sorting.core;

import com.dsa2.sorting.model.InstrumentationMetrics;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Alternative / Optimized Method: Natural Merge Sort with Binary Insertion Sort
 * for short runs and a single reusable scratch buffer.
 *
 * <p>Why this is a strong alternative for expensive comparisons:
 * <ul>
 *   <li>Detects pre-existing ascending runs (and strictly descending runs, which it
 *       reverses safely without violating stability) in O(n).</li>
 *   <li>Uses Binary Insertion Sort to extend short runs up to {@code MIN_RUN = 32},
 *       reducing comparisons on small blocks to O(k log k) while keeping cache locality.</li>
 *   <li>Merges runs using a single pre-allocated scratch buffer and skips merges when
 *       adjacent runs are already ordered.</li>
 * </ul>
 * </p>
 */
public final class NaturalMergeSort implements SortAlgorithm {
    private static final int MIN_RUN = 32;
    private static final int BYTES_PER_OBJECT_REF = 8;

    @Override
    public String name() {
        return "NaturalMergeSort";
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
        int n = arr.length;
        if (n > 1) {
            int[] runStarts = new int[n / MIN_RUN + 4];
            int[] runLengths = new int[n / MIN_RUN + 4];
            int runCount = 0;

            int idx = 0;
            while (idx < n) {
                int runLen = countRunAndMakeAscending(arr, idx, n, cmp, metrics);
                int force = Math.min(MIN_RUN, n - idx);
                if (runLen < force) {
                    binaryInsertionSort(arr, idx, idx + force - 1, idx + runLen, cmp, metrics);
                    runLen = force;
                }
                if (runCount == runStarts.length) {
                    runStarts = java.util.Arrays.copyOf(runStarts, runStarts.length * 2);
                    runLengths = java.util.Arrays.copyOf(runLengths, runLengths.length * 2);
                }
                runStarts[runCount] = idx;
                runLengths[runCount] = runLen;
                runCount++;
                idx += runLen;
            }

            if (runCount > 1) {
                SortableRecord[] scratch = new SortableRecord[n];
                metrics.recordAuxiliaryAllocation(n, BYTES_PER_OBJECT_REF);

                // Bottom-up pairwise merging of natural runs
                while (runCount > 1) {
                    int nextCount = 0;
                    for (int r = 0; r < runCount; r += 2) {
                        if (r + 1 < runCount) {
                            int left = runStarts[r];
                            int mid = left + runLengths[r] - 1;
                            int right = runStarts[r + 1] + runLengths[r + 1] - 1;
                            if (cmp.compare(arr[mid], arr[mid + 1]) > 0) {
                                MergeHelper.merge(arr, scratch, left, mid, right, cmp, metrics);
                            }
                            runStarts[nextCount] = left;
                            runLengths[nextCount] = runLengths[r] + runLengths[r + 1];
                            nextCount++;
                        } else {
                            runStarts[nextCount] = runStarts[r];
                            runLengths[nextCount] = runLengths[r];
                            nextCount++;
                        }
                    }
                    runCount = nextCount;
                }
            }
        }
        metrics.setElapsedNanos(System.nanoTime() - startNanos);

        return new SortResult(name(), isStable(), arr, metrics);
    }

    private static int countRunAndMakeAscending(SortableRecord[] arr, int low, int highExclusive,
                                                InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        int runHi = low + 1;
        if (runHi == highExclusive) {
            return 1;
        }
        if (cmp.compare(arr[runHi++], arr[low]) < 0) {
            // Strictly descending run: safe to reverse while preserving stability
            while (runHi < highExclusive && cmp.compare(arr[runHi], arr[runHi - 1]) < 0) {
                runHi++;
            }
            reverseRange(arr, low, runHi - 1, metrics);
        } else {
            // Non-decreasing run
            while (runHi < highExclusive && cmp.compare(arr[runHi], arr[runHi - 1]) >= 0) {
                runHi++;
            }
        }
        return runHi - low;
    }

    private static void reverseRange(SortableRecord[] arr, int low, int high, InstrumentationMetrics metrics) {
        while (low < high) {
            SortableRecord tmp = arr[low];
            arr[low] = arr[high];
            arr[high] = tmp;
            metrics.incrementSwaps();
            metrics.addMoves(3);
            low++;
            high--;
        }
    }

    private static void binaryInsertionSort(SortableRecord[] arr, int low, int high, int start,
                                            InstrumentedComparator cmp, InstrumentationMetrics metrics) {
        for (int i = start; i <= high; i++) {
            SortableRecord pivot = arr[i];
            int left = low;
            int right = i;
            while (left < right) {
                int mid = left + ((right - left) >>> 1);
                if (cmp.compare(pivot, arr[mid]) < 0) {
                    right = mid;
                } else {
                    left = mid + 1;
                }
            }
            int shiftCount = i - left;
            if (shiftCount > 0) {
                System.arraycopy(arr, left, arr, left + 1, shiftCount);
                metrics.addMoves(shiftCount);
                arr[left] = pivot;
                metrics.incrementMoves();
            }
        }
    }
}
