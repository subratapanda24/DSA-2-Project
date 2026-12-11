# Case Study No. 140: Sorting with Expensive Comparisons
**4-Slide Presentation Summary**

---

## Slide 1 — Problem, Invariants & Architecture
- **Problem**: Sorting `SortableRecord(id, key, payload)` items where `key` is a long string (up to 1,040 chars with shared prefixes), making comparisons the dominant cost.
- **Modular Java Architecture**:
  - `model/`: `SortableRecord`, `InstrumentationMetrics`, `SortResult`
  - `core/`: `InsertionSort` (baseline), `MergeSort`, `QuickSort` (deterministic median-of-3), `HeapSort`, `NaturalMergeSort` (alternative)
  - `data/` & `validation/`: `DatasetGenerator` (6 distributions), `DatasetIO` (TSV), `SortValidator` (5 formal invariants + `Arrays.sort` oracle)
  - `benchmark/`: `BenchmarkRunner` (2 warmup + 7 measured runs, seed `2026140`)
- **Links**: [Algorithm Design](algorithm_design.md) | [Source Code](../src/main/java/com/dsa2/sorting/)

---

## Slide 2 — Experimental Setup & Core Comparison ($n = 16{,}000$)
- **Environment**: OpenJDK 26.0.2.1 (64-Bit Server VM), Mac OS X 27.3 (`aarch64`), 10 cores, 4096 MiB heap.
- **Key Observation (`RANDOM`, $n = 16{,}000$)**:
  - `NaturalMergeSort`: **203,302** cmps | 425,420 moves | **29.305 ms** (median)
  - `MergeSort`: **213,604** cmps | 425,106 moves | **33.349 ms**
  - `QuickSort`: **297,842** cmps | 171,408 moves | **38.901 ms**
  - `HeapSort`: **397,750** cmps | 628,062 moves | **45.854 ms**
- **Insight**: `QuickSort` does $2.48\times$ fewer moves than `MergeSort`, yet is slower because comparisons dominate.
- **Links**: [Summary Table](../results/summary_table.md) | [Raw CSV](../results/raw_benchmarks.csv)

---

## Slide 3 — Adversarial & Baseline Behavior
- **Expensive Comparisons (`LONG_COMMON_PREFIX`, $n = 16{,}000$)**:
  - Same key-comparison count as `RANDOM` ($213{,}887$ vs. $213{,}604$ for `MergeSort`), but **$13.5\times$ slower** ($451.073\text{ ms}$ vs. $33.349\text{ ms}$) due to $219.4\text{M}$ character comparisons.
- **Adversarial Stress (`MEDIAN_OF_THREE_KILLER`, $n = 16{,}000$)**:
  - `QuickSort` spikes to **713,055** cmps (**198.207 ms**) vs. `NaturalMergeSort` at **31,998** cmps (**9.562 ms**).
- **Baseline Win (`SORTED`, $n = 16{,}000$)**:
  - `InsertionSort` finishes in **15,999** cmps, **0** moves, **3.120 ms** (vs. `HeapSort` **75.062 ms**).
- **Charts**: [Comparisons vs. n](../results/charts/comparisons_vs_n.png) | [Runtime vs. n](../results/charts/runtime_vs_n.png) | [Distributions](../results/charts/distribution_breakdown.png)

---

## Slide 4 — Conclusions, Limitations & Next Steps
- **Recommendation**: Choose **`NaturalMergeSort`** (or `MergeSort` with a reusable buffer) for expensive-comparison workloads—it minimizes comparisons, preserves stability, and adapts to $O(n)$ on sorted/reverse-sorted runs.
- **Limitation**: In Java, moving object references is cheap (8 bytes); value-copied large structs would penalize merge-based data movement more heavily.
- **Follow-Up Experiment**: Evaluate **MSD Radix / 64-bit Prefix-Cached Hybrid Sort** to cut character-comparison depth on long common prefixes.
- **Links**: [Analytical Report](analytical_report.md) | [Test Suite](../src/test/java/com/dsa2/sorting/SortingSuiteTest.java) | [Build/Run Guide](../README.md)
