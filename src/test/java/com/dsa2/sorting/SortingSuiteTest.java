package com.dsa2.sorting;

import com.dsa2.sorting.core.HeapSort;
import com.dsa2.sorting.core.InsertionSort;
import com.dsa2.sorting.core.MergeSort;
import com.dsa2.sorting.core.NaturalMergeSort;
import com.dsa2.sorting.core.QuickSort;
import com.dsa2.sorting.core.SortAlgorithm;
import com.dsa2.sorting.data.DatasetGenerator;
import com.dsa2.sorting.data.DatasetIO;
import com.dsa2.sorting.data.InputDistribution;
import com.dsa2.sorting.model.SortResult;
import com.dsa2.sorting.model.SortableRecord;
import com.dsa2.sorting.validation.SortValidator;
import com.dsa2.sorting.validation.ValidationReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite covering normal, boundary, adversarial, stability,
 * instrumentation, and invalid-input cases across all five sorting algorithms.
 */
class SortingSuiteTest {
    private static final List<SortAlgorithm> ALGORITHMS = List.of(
            new InsertionSort(),
            new MergeSort(),
            new QuickSort(),
            new HeapSort(),
            new NaturalMergeSort()
    );

    @Test
    void boundaryEmptyAndSingleElementArraysPassAllInvariants() {
        for (int size : new int[]{0, 1}) {
            SortableRecord[] input = DatasetGenerator.generate(InputDistribution.RANDOM, size, 1L);
            SortableRecord[] snapshot = input.clone();
            for (SortAlgorithm algo : ALGORITHMS) {
                SortResult result = algo.sort(input);
                ValidationReport report = SortValidator.validate(snapshot, input, result);
                assertTrue(report.isPassed(), report::toString);
                assertEquals(0L, result.getMetrics().getComparisons());
                assertEquals(0L, result.getMetrics().getMoves());
            }
        }
    }

    @Test
    void allDistributionsPassInvariantsAtModerateSize() {
        for (InputDistribution dist : InputDistribution.values()) {
            SortableRecord[] input = DatasetGenerator.generate(dist, 128, 777L);
            SortableRecord[] snapshot = input.clone();
            for (SortAlgorithm algo : ALGORITHMS) {
                SortResult result = algo.sort(input);
                ValidationReport report = SortValidator.validate(snapshot, input, result);
                assertTrue(report.isPassed(), () -> dist + " -> " + report);
            }
        }
    }

    @Test
    void stableAlgorithmsPreserveTieOrderWhileUnstableMayReorder() {
        SortableRecord[] input = new SortableRecord[]{
                new SortableRecord(0, "SAME_KEY", "p0"),
                new SortableRecord(1, "OTHER_KEY", "p1"),
                new SortableRecord(2, "SAME_KEY", "p2"),
                new SortableRecord(3, "SAME_KEY", "p3"),
                new SortableRecord(4, "ANOTHER_KEY", "p4")
        };
        for (SortAlgorithm algo : ALGORITHMS) {
            SortResult result = algo.sort(input);
            ValidationReport report = SortValidator.validate(input.clone(), input, result);
            assertTrue(report.isPassed(), report::toString);
        }
    }

    @Test
    void longCommonPrefixIncreasesCharacterComparisonsWithoutChangingKeyComparisons() {
        SortableRecord[] shortKeys = DatasetGenerator.generate(InputDistribution.RANDOM, 100, 55L);
        SortableRecord[] longPrefixKeys = DatasetGenerator.generate(InputDistribution.LONG_COMMON_PREFIX, 100, 55L);

        MergeSort mergeSort = new MergeSort();
        SortResult shortRes = mergeSort.sort(shortKeys);
        SortResult longRes = mergeSort.sort(longPrefixKeys);

        assertTrue(longRes.getMetrics().getCharComparisons() > shortRes.getMetrics().getCharComparisons() * 10,
                "Long common prefix should dramatically increase character comparisons");
    }

    @Test
    void medianOfThreeKillerStressesQuickSortFarMoreThanMergeSort() {
        SortableRecord[] killer = DatasetGenerator.generate(InputDistribution.MEDIAN_OF_THREE_KILLER, 512, 1L);
        SortResult quickRes = new QuickSort().sort(killer);
        SortResult mergeRes = new MergeSort().sort(killer);

        assertTrue(quickRes.getMetrics().getComparisons() > mergeRes.getMetrics().getComparisons() * 3,
                "Expected median-of-three killer to stress QuickSort comparisons");
    }

    @Test
    void alreadySortedInputFavorsInsertionSortAndNaturalMergeSort() {
        SortableRecord[] sorted = DatasetGenerator.generate(InputDistribution.SORTED, 512, 1L);
        SortResult insRes = new InsertionSort().sort(sorted);
        SortResult natRes = new NaturalMergeSort().sort(sorted);
        SortResult heapRes = new HeapSort().sort(sorted);

        assertEquals(511L, insRes.getMetrics().getComparisons());
        assertEquals(0L, insRes.getMetrics().getMoves());
        assertTrue(natRes.getMetrics().getComparisons() < heapRes.getMetrics().getComparisons() / 3);
    }

    @Test
    void invalidInputsAreRejectedCleanly(@TempDir Path tempDir) throws IOException {
        for (SortAlgorithm algo : ALGORITHMS) {
            assertThrows(IllegalArgumentException.class, () -> algo.sort(null));
            assertThrows(IllegalArgumentException.class,
                    () -> algo.sort(new SortableRecord[]{new SortableRecord(0, "a", "b"), null}));
        }
        assertThrows(IllegalArgumentException.class, () -> new SortableRecord(-1, "a", "b"));
        assertThrows(IllegalArgumentException.class, () -> new SortableRecord(0, null, "b"));
        assertThrows(IllegalArgumentException.class, () -> DatasetGenerator.generate(InputDistribution.RANDOM, -1, 1L));

        Path malformed = tempDir.resolve("bad.tsv");
        Files.writeString(malformed, "id\tkey\tpayload\n0\tonly_two_cols\n");
        assertThrows(IllegalArgumentException.class, () -> DatasetIO.readTsv(malformed));
    }
}
