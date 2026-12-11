package com.dsa2.sorting.core;

import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

/**
 * Common strategy interface for all comparison-based sorting algorithms evaluated
 * in Case Study 140.
 *
 * <p>Implementations must not mutate the caller's {@code input} array; they should
 * clone the array prior to starting the timed sorting phase.</p>
 */
public interface SortAlgorithm {
    /**
     * @return Human-readable algorithm identifier used in reports and CSV outputs.
     */
    String name();

    /**
     * @return {@code true} if equal-key records are guaranteed to preserve their
     *         original relative order.
     */
    boolean isStable();

    /**
     * Sorts a defensive copy of {@code input} and returns the sorted array together
     * with exact operation and timing metrics.
     *
     * @param input non-null array of non-null {@link SortableRecord} elements
     * @return {@link SortResult} containing sorted records and collected metrics
     * @throws IllegalArgumentException if {@code input} is null or contains null elements
     */
    SortResult sort(SortableRecord[] input);

    /**
     * Validates that the input array is non-null and contains no null elements,
     * then returns a shallow defensive copy.
     */
    static SortableRecord[] validateAndCopy(SortableRecord[] input) {
        if (input == null) {
            throw new IllegalArgumentException("Input array must not be null");
        }
        for (int i = 0; i < input.length; i++) {
            if (input[i] == null) {
                throw new IllegalArgumentException("Input array contains null element at index " + i);
            }
        }
        return input.clone();
    }
}
