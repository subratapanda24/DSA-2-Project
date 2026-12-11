package com.dsa2.sorting.validation;

import java.util.Collections;
import java.util.List;

/**
 * Structured outcome of validating a {@link com.dsa2.sorting.model.SortResult}
 * against correctness invariants and an independent oracle.
 */
public final class ValidationReport {
    private final String algorithmName;
    private final boolean passed;
    private final List<String> violations;

    public ValidationReport(String algorithmName, List<String> violations) {
        this.algorithmName = algorithmName;
        this.violations = Collections.unmodifiableList(violations);
        this.passed = violations.isEmpty();
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public boolean isPassed() {
        return passed;
    }

    public List<String> getViolations() {
        return violations;
    }

    @Override
    public String toString() {
        if (passed) {
            return algorithmName + ": PASS";
        }
        return algorithmName + ": FAIL -> " + String.join("; ", violations);
    }
}
