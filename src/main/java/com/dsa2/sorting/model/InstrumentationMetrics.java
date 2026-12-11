package com.dsa2.sorting.model;

/**
 * Mutable instrumentation counters collected during a single sorting execution.
 *
 * <p>Accounting conventions:
 * <ul>
 *   <li>{@code comparisons}: number of {@code compare(a, b)} invocations.</li>
 *   <li>{@code charComparisons}: number of character comparisons performed before
 *       a mismatch or string termination is found.</li>
 *   <li>{@code moves}: number of element writes into an array slot
 *       (e.g., an in-place swap of two elements performs 3 moves; shifting/merging
 *       writes 1 move per assignment).</li>
 *   <li>{@code swaps}: number of explicit two-element swap operations.</li>
 *   <li>{@code auxiliaryAllocations}: number of auxiliary array allocations.</li>
 *   <li>{@code auxiliaryBytesEstimated}: estimated peak auxiliary heap bytes allocated
 *       by the algorithm (excluding the input array itself).</li>
 * </ul>
 * </p>
 */
public final class InstrumentationMetrics {
    private long comparisons;
    private long charComparisons;
    private long moves;
    private long swaps;
    private long auxiliaryAllocations;
    private long auxiliaryBytesEstimated;
    private long elapsedNanos;

    public void incrementComparisons() {
        comparisons++;
    }

    public void addCharComparisons(long count) {
        charComparisons += count;
    }

    public void incrementMoves() {
        moves++;
    }

    public void addMoves(long count) {
        moves += count;
    }

    public void incrementSwaps() {
        swaps++;
    }

    public void recordAuxiliaryAllocation(long elementsAllocated, int bytesPerReference) {
        auxiliaryAllocations++;
        auxiliaryBytesEstimated += elementsAllocated * bytesPerReference;
    }

    public void setElapsedNanos(long elapsedNanos) {
        this.elapsedNanos = elapsedNanos;
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getCharComparisons() {
        return charComparisons;
    }

    public long getMoves() {
        return moves;
    }

    public long getSwaps() {
        return swaps;
    }

    public long getAuxiliaryAllocations() {
        return auxiliaryAllocations;
    }

    public long getAuxiliaryBytesEstimated() {
        return auxiliaryBytesEstimated;
    }

    public long getElapsedNanos() {
        return elapsedNanos;
    }

    public double getElapsedMillis() {
        return elapsedNanos / 1_000_000.0;
    }

    @Override
    public String toString() {
        return String.format(
                "Metrics{cmp=%d, charCmp=%d, moves=%d, swaps=%d, auxAllocs=%d, auxBytes=%d, time=%.3f ms}",
                comparisons, charComparisons, moves, swaps,
                auxiliaryAllocations, auxiliaryBytesEstimated, getElapsedMillis());
    }
}
