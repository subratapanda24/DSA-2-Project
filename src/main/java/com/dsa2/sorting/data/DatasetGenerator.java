package com.dsa2.sorting.data;

import com.dsa2.sorting.model.SortableRecord;

import java.util.Arrays;
import java.util.Random;

/**
 * Deterministic, seeded dataset generator for reproducible experiments.
 * Separates data generation from sorting algorithm implementations.
 */
public final class DatasetGenerator {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private DatasetGenerator() {
    }

    public static SortableRecord[] generate(InputDistribution distribution, int size, long seed) {
        if (size < 0) {
            throw new IllegalArgumentException("Dataset size must be non-negative, got: " + size);
        }
        if (distribution == null) {
            throw new IllegalArgumentException("Distribution must not be null");
        }

        Random rng = new Random(seed);
        return switch (distribution) {
            case RANDOM -> generateRandom(size, 64, 32, rng);
            case SORTED -> generateSorted(size, 128, rng);
            case REVERSE_SORTED -> generateReverseSorted(size, 128, rng);
            case MANY_EQUAL_KEYS -> generateManyEqualKeys(size, 8, 256, rng);
            case LONG_COMMON_PREFIX -> generateLongCommonPrefix(size, 1024, 16, rng);
            case MEDIAN_OF_THREE_KILLER -> generateMedianOfThreeKiller(size);
        };
    }

    private static SortableRecord[] generateRandom(int size, int prefixLen, int suffixLen, Random rng) {
        String sharedPrefix = randomString(prefixLen, rng);
        SortableRecord[] records = new SortableRecord[size];
        for (int i = 0; i < size; i++) {
            String key = sharedPrefix + randomString(suffixLen, rng);
            records[i] = new SortableRecord(i, key, "payload-" + i);
        }
        return records;
    }

    private static SortableRecord[] generateSorted(int size, int keyLen, Random rng) {
        SortableRecord[] records = generateRandom(size, Math.max(16, keyLen - 16), 16, rng);
        Arrays.sort(records);
        SortableRecord[] reindexed = new SortableRecord[size];
        for (int i = 0; i < size; i++) {
            reindexed[i] = new SortableRecord(i, records[i].getKey(), "payload-" + i);
        }
        return reindexed;
    }

    private static SortableRecord[] generateReverseSorted(int size, int keyLen, Random rng) {
        SortableRecord[] sorted = generateSorted(size, keyLen, rng);
        SortableRecord[] reversed = new SortableRecord[size];
        for (int i = 0; i < size; i++) {
            reversed[i] = new SortableRecord(i, sorted[size - 1 - i].getKey(), "payload-" + i);
        }
        return reversed;
    }

    private static SortableRecord[] generateManyEqualKeys(int size, int distinctCount, int keyLen, Random rng) {
        String basePrefix = randomString(Math.max(16, keyLen - 12), rng);
        String[] pool = new String[distinctCount];
        for (int d = 0; d < distinctCount; d++) {
            pool[d] = basePrefix + String.format("%04d-", d) + randomString(7, rng);
        }
        SortableRecord[] records = new SortableRecord[size];
        for (int i = 0; i < size; i++) {
            String key = pool[rng.nextInt(distinctCount)];
            records[i] = new SortableRecord(i, key, "payload-" + i);
        }
        return records;
    }

    private static SortableRecord[] generateLongCommonPrefix(int size, int prefixLen, int suffixLen, Random rng) {
        StringBuilder prefixBuilder = new StringBuilder(prefixLen);
        for (int i = 0; i < prefixLen; i++) {
            prefixBuilder.append((char) ('A' + (i % 26)));
        }
        String sharedPrefix = prefixBuilder.toString();

        SortableRecord[] records = new SortableRecord[size];
        for (int i = 0; i < size; i++) {
            String key = sharedPrefix + randomString(suffixLen, rng);
            records[i] = new SortableRecord(i, key, "payload-" + i);
        }
        return records;
    }

    /**
     * Constructs a deterministic killer sequence for median-of-three Quicksort
     * (paired with long keys) where the median-of-three pivot repeatedly lands
     * near an extreme of the subarray.
     */
    private static SortableRecord[] generateMedianOfThreeKiller(int size) {
        int[] order = new int[size];
        for (int i = 0; i < size; i++) {
            order[i] = i;
        }
        // Build killer order by placing smallest elements at (low, mid) recursively
        int[] killer = new int[size];
        for (int i = 0; i < size; i++) {
            killer[i] = i;
        }
        if (size >= 3) {
            int half = size / 2;
            for (int i = 0; i < half; i++) {
                killer[i] = (i % 2 == 0) ? i : (size - 1 - i);
            }
            for (int i = half; i < size; i++) {
                killer[i] = (i % 2 == 0) ? (size - 1 - (i - half)) : (i - half);
            }
            // Refine into Musser-style median-of-three killer for middle-element pivot
            for (int i = 0; i < half; i++) {
                killer[i] = 2 * i;
            }
            for (int i = half; i < size; i++) {
                killer[i] = 2 * (i - half) + 1;
            }
            // Reverse second half to force skewed median-of-three partitions
            for (int l = half, r = size - 1; l < r; l++, r--) {
                int tmp = killer[l];
                killer[l] = killer[r];
                killer[r] = tmp;
            }
        }

        String prefix = "KILLER_KEY_PREFIX_".repeat(8);
        SortableRecord[] records = new SortableRecord[size];
        for (int i = 0; i < size; i++) {
            String key = prefix + String.format("%08d", killer[i]);
            records[i] = new SortableRecord(i, key, "payload-" + i);
        }
        return records;
    }

    private static String randomString(int length, Random rng) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHABET.charAt(rng.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
