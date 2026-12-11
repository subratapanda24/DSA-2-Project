package com.dsa2.sorting.data;

/**
 * Input distributions used to evaluate sorting algorithms under normal,
 * boundary, and adversarial conditions.
 */
public enum InputDistribution {
    RANDOM("Random keys with moderate prefix"),
    SORTED("Already sorted ascending"),
    REVERSE_SORTED("Strictly reverse-sorted descending"),
    MANY_EQUAL_KEYS("Many duplicate keys (8 distinct keys)"),
    LONG_COMMON_PREFIX("Adversarial 1024-char shared prefix"),
    MEDIAN_OF_THREE_KILLER("Adversarial median-of-three killer");

    private final String description;

    InputDistribution(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
