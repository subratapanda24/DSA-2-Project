package com.dsa2.sorting.validation;

import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Independent correctness oracle and invariant verifier for sorting outputs.
 *
 * <p>Checks five formal invariants:
 * <ol>
 *   <li>Length and non-null preservation</li>
 *   <li>Non-decreasing lexicographical key order</li>
 *   <li>Exact multiset (permutation) preservation</li>
 *   <li>Stability on equal keys (when {@code result.isStable()} is true)</li>
 *   <li>Agreement with Java's {@link Arrays#sort(Object[])} oracle on keys, plus
 *       non-mutation of the caller's input snapshot</li>
 * </ol>
 * </p>
 */
public final class SortValidator {
    private SortValidator() {
    }

    public static ValidationReport validate(SortableRecord[] originalInputSnapshot,
                                            SortableRecord[] currentInputArray,
                                            SortResult result) {
        List<String> violations = new ArrayList<>();
        SortableRecord[] actual = result.getSortedRecords();

        // Invariant 0: Caller input immutability
        if (!Arrays.equals(originalInputSnapshot, currentInputArray)) {
            violations.add("Input array was mutated during sort");
        }

        // Invariant 1: Length & non-null preservation
        if (actual == null) {
            violations.add("Sorted output array is null");
            return new ValidationReport(result.getAlgorithmName(), violations);
        }
        if (actual.length != originalInputSnapshot.length) {
            violations.add("Length mismatch: expected " + originalInputSnapshot.length + ", got " + actual.length);
            return new ValidationReport(result.getAlgorithmName(), violations);
        }
        for (int i = 0; i < actual.length; i++) {
            if (actual[i] == null) {
                violations.add("Null element in output at index " + i);
                return new ValidationReport(result.getAlgorithmName(), violations);
            }
        }

        // Invariant 2: Non-decreasing key order
        for (int i = 0; i < actual.length - 1; i++) {
            if (actual[i].getKey().compareTo(actual[i + 1].getKey()) > 0) {
                violations.add("Order violation at index " + i + ": '"
                        + actual[i].getKey() + "' > '" + actual[i + 1].getKey() + "'");
                break;
            }
        }

        // Invariant 3: Multiset (permutation) preservation
        Map<SortableRecord, Integer> expectedCounts = new HashMap<>(originalInputSnapshot.length * 2);
        for (SortableRecord r : originalInputSnapshot) {
            expectedCounts.merge(r, 1, Integer::sum);
        }
        for (SortableRecord r : actual) {
            Integer remaining = expectedCounts.get(r);
            if (remaining == null || remaining == 0) {
                violations.add("Multiset violation: unexpected or extra record id=" + r.getId());
                break;
            }
            if (remaining == 1) {
                expectedCounts.remove(r);
            } else {
                expectedCounts.put(r, remaining - 1);
            }
        }
        if (!expectedCounts.isEmpty()) {
            violations.add("Multiset violation: missing " + expectedCounts.size() + " distinct records");
        }

        // Invariant 4: Stability (for stable algorithms)
        if (result.isStable()) {
            for (int i = 0; i < actual.length - 1; i++) {
                if (actual[i].getKey().equals(actual[i + 1].getKey())
                        && actual[i].getId() > actual[i + 1].getId()) {
                    violations.add("Stability violation at index " + i + ": id "
                            + actual[i].getId() + " precedes id " + actual[i + 1].getId()
                            + " for equal key");
                    break;
                }
            }
        }

        // Invariant 5: Independent oracle (Arrays.sort) key sequence agreement
        SortableRecord[] oracle = originalInputSnapshot.clone();
        Arrays.sort(oracle);
        for (int i = 0; i < oracle.length; i++) {
            if (!oracle[i].getKey().equals(actual[i].getKey())) {
                violations.add("Oracle key mismatch at index " + i);
                break;
            }
        }

        return new ValidationReport(result.getAlgorithmName(), violations);
    }
}
