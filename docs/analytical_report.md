# Analytical Report — Case Study No. 140: Sorting with Expensive Comparisons

## 1. Executive Summary

This study evaluates five comparison-based sorting algorithms—**Insertion Sort** (baseline), **Merge Sort** (primary 1), **Quicksort** with deterministic median-of-three partitioning (primary 2), **Heap Sort** (primary 3), and **Natural Merge Sort** with binary insertion for short runs (alternative)—on datasets of `SortableRecord` items with long string keys. All experiments were executed under controlled warmup and repeated-trial conditions with exact operation instrumentation (key comparisons, character comparisons, array moves, swaps, and auxiliary allocations) alongside an independent validation oracle.

Our measurements demonstrate that when comparisons are expensive, **comparison count—not swap count—dominates wall-clock runtime**:
- Across `RANDOM` ($n = 16{,}000$), `NaturalMergeSort` ($203{,}302$ comparisons, $29.305\text{ ms}$ median) and `MergeSort` ($213{,}604$ comparisons, $33.349\text{ ms}$) outperform `QuickSort` ($297{,}842$ comparisons, $38.901\text{ ms}$) and `HeapSort` ($397{,}750$ comparisons, $45.854\text{ ms}$), even though `QuickSort` performs $2.48\times$ fewer array moves ($171{,}408$ vs. $425{,}106$) and zero auxiliary heap allocations.
- On `LONG_COMMON_PREFIX` ($n = 16{,}000$, 1,024-character shared prefix), `MergeSort` executes virtually the same number of key comparisons ($213{,}887$) as on `RANDOM` ($213{,}604$), yet median runtime increases **$13.5\times$** ($451.073\text{ ms}$ vs. $33.349\text{ ms}$) because character comparisons jump from $14.0\text{M}$ to $219.4\text{M}$.
- On `SORTED` ($n = 16{,}000$), the baseline `InsertionSort` ($15{,}999$ comparisons, $0$ moves, $3.120\text{ ms}$) and `NaturalMergeSort` ($15{,}999$ comparisons, $3.382\text{ ms}$) achieve linear-time performance, beating `HeapSort` ($75.062\text{ ms}$) by more than $22\times$.

---

## 2. Experimental Context & Methodology

- **Hardware / OS**: Mac OS X 27.3 (`aarch64`), 10 available processors.
- **JVM**: OpenJDK 26.0.2.1 (64-Bit Server VM), 4096 MiB max heap.
- **Protocol**: 2 unmeasured JIT warmup iterations followed by 7 measured iterations per `(distribution, n, algorithm)` cell, using deterministic seed `2026140`.
- **Sizes**: $n \in \{250, 1{,}000, 4{,}000, 16{,}000\}$ (with `InsertionSort` capped at $n \le 1{,}000$ on unsorted distributions due to $O(n^2)$ scaling, and evaluated up to $n = 16{,}000$ on `SORTED`).
- **Validation**: Every timed run was verified by `SortValidator` against five invariants (length/non-null, non-decreasing order, multiset preservation, stability for stable algorithms, and `Arrays.sort` oracle agreement + input immutability). All executed cells passed (`PASS`).

---

## 3. Quantitative Results & Chart Interpretation

![Key Comparisons vs. Input Size](../results/charts/comparisons_vs_n.png)

### 3.1 Key Comparisons vs. Input Size
- On `RANDOM` inputs, `NaturalMergeSort` and `MergeSort` track closely above the information-theoretic lower bound $\log_2(n!) \approx n \log_2 n - 1.4427\,n$. At $n = 16{,}000$, `NaturalMergeSort` uses $203{,}302$ comparisons ($\approx 0.91\,n \log_2 n$) and `MergeSort` uses $213{,}604$ ($\approx 0.96\,n \log_2 n$).
- `QuickSort` (median-of-three) requires $297{,}842$ comparisons ($+39.4\%$ over `MergeSort`), while `HeapSort` requires $397{,}750$ comparisons ($+86.2\%$ over `MergeSort`).
- On `MEDIAN_OF_THREE_KILLER` ($n = 16{,}000$), `QuickSort` degrades to $713{,}055$ comparisons ($198.207\text{ ms}$ median), which is $8.54\times$ `MergeSort` ($83{,}454$ comparisons, $28.184\text{ ms}$) and $22.28\times$ `NaturalMergeSort` ($31{,}998$ comparisons, $9.562\text{ ms}$). Because `NaturalMergeSort` detects the two monotonic halves in the killer sequence, it resolves the entire input in $O(n)$ comparisons!

![Median Wall-Clock Runtime vs. Input Size](../results/charts/runtime_vs_n.png)

### 3.2 Why Wall-Clock Time Alone Misleads
Comparing `RANDOM` vs. `LONG_COMMON_PREFIX` reveals why wall-clock time without operation counters cannot isolate an algorithm's bottleneck:
- In `RANDOM` ($n = 16{,}000$), `MergeSort` ($33.349\text{ ms}$) is $1.17\times$ faster than `QuickSort` ($38.901\text{ ms}$) and $1.38\times$ faster than `HeapSort` ($45.854\text{ ms}$).
- In `LONG_COMMON_PREFIX` ($n = 16{,}000$), `MergeSort` ($451.073\text{ ms}$) widens its absolute lead over `QuickSort` ($507.072\text{ ms}$, $+56.0\text{ ms}$) and `HeapSort` ($632.182\text{ ms}$, $+181.1\text{ ms}$), while `NaturalMergeSort` finishes in $391.935\text{ ms}$.
- Notably, `HeapSort`'s $2\times$ comparison overhead is compounded by non-sequential tree-index accesses (`2i + 1`, `2i + 2`), whereas `MergeSort` and `NaturalMergeSort` stream sequentially through `arr` and `scratch`, improving L1/L2 cache prefetching.

![Comparison Count Across Input Distributions](../results/charts/distribution_breakdown.png)

### 3.3 Distribution Breakdown ($n = 4{,}000$)
- **`SORTED`**: `InsertionSort` ($3{,}999$ comparisons, $0$ moves, $0.767\text{ ms}$), `MergeSort` ($3{,}999$ comparisons via mid-boundary skip, $0.982\text{ ms}$), and `NaturalMergeSort` ($3{,}999$ comparisons, $1.028\text{ ms}$) all achieve $O(n)$ work. `HeapSort` still performs $86{,}576$ comparisons ($15.811\text{ ms}$) because Floyd's heapify + sift-down does not exploit existing order.
- **`REVERSE_SORTED`**: `NaturalMergeSort` detects a single strictly descending run, reverses it in-place in $6{,}000$ moves, and finishes in $3{,}999$ comparisons ($0.927\text{ ms}$), beating `MergeSort` ($27{,}727$ comparisons, $6.788\text{ ms}$) by $7.3\times$.
- **`MANY_EQUAL_KEYS`**: `NaturalMergeSort` ($41{,}167$ comparisons, $19.534\text{ ms}$) and `MergeSort` ($43{,}578$ comparisons, $22.483\text{ ms}$) remain stable and fast. `QuickSort` ($58{,}381$ comparisons, $33.973\text{ ms}$) avoids $O(n^2)$ collapse because Hoare partitioning splits equal keys evenly, though it loses stability.

---

## 4. Deeper Algorithmic Analysis

### 4.1 What Dominates the Workload?
When keys are long strings with shared prefixes, the total cost is:
$$T(n) \approx c_{\text{cmp}} \cdot L_{\text{avg}} \cdot C(n) + c_{\text{move}} \cdot M(n) + c_{\text{alloc}}$$
Because Java arrays store 8-byte object references (`SortableRecord` pointers), $c_{\text{move}}$ is a single pointer copy, whereas $c_{\text{cmp}} \cdot L_{\text{avg}}$ can exceed $1{,}000$ character comparisons plus cache misses dereferencing `String.value[]`. Consequently, minimizing $C(n)$ (key comparisons) is far more impactful than minimizing $M(n)$ (pointer moves).

### 4.2 Guarantees vs. Non-Guarantees
- **`MergeSort` & `NaturalMergeSort`**: Guarantee $\Theta(n \log n)$ worst-case comparisons, stability, and $O(n)$ auxiliary memory (1 heap allocation of $8n$ bytes for object references). They do **not** guarantee $O(1)$ space.
- **`QuickSort` (Median-of-Three)**: Guarantees $O(\log n)$ stack depth (via tail-call elimination) and $O(1)$ heap allocations. It does **not** guarantee $O(n \log n)$ worst-case time (vulnerable to `MEDIAN_OF_THREE_KILLER`) or stability.
- **`HeapSort`**: Guarantees $O(n \log n)$ worst-case time and $O(1)$ auxiliary space. It does **not** guarantee stability, adaptivity on sorted inputs, or cache-friendly sequential access.
- **`InsertionSort`**: Guarantees $O(n)$ best-case time on sorted inputs, stability, and $O(1)$ space. It does **not** scale beyond small $n$ on unsorted data.

### 4.3 Explaining Discrepancies (Tie-Breaking vs. Bugs)
In the hand-worked example ($n = 8$, three `PREFIX_000_ALPHA` records at IDs `1`, `3`, `5`), all five algorithms return identical sorted key sequences, but differ on tie order:
- `InsertionSort`, `MergeSort`, `NaturalMergeSort`: `[id=1, id=3, id=5]`
- `QuickSort`: `[id=5, id=1, id=3]`
- `HeapSort`: `[id=5, id=3, id=1]`

Reducing this to a 5-element test (`SortingSuiteTest.stableAlgorithmsPreserveTieOrderWhileUnstableMayReorder`) confirms that the difference is **not a bug**, but an expected consequence of stability vs. instability when `compareTo` compares only `key` and ignores `id`.

---

## 5. Recommendation, Limitation, and Follow-Up Experiment

- **Recommendation**: For sorting records with expensive comparisons, **use `NaturalMergeSort` (or `MergeSort` with a reusable scratch buffer)**. `NaturalMergeSort` achieves the lowest comparison counts across all six distributions, preserves stability, adapts to $O(n)$ on sorted/reverse-sorted runs, and avoids repeated per-call allocations. Use `HeapSort` only when strict $O(1)$ auxiliary memory is mandated and $2\times$ comparison overhead is acceptable.
- **Limitation**: In Java, `SortableRecord` is a reference type, so array moves only copy 8-byte pointers. If records were value-copied structs (e.g., large inline byte buffers in C/C++), `MergeSort`'s $2.5\times$ higher move count relative to `QuickSort` would carry a much larger penalty.
- **Follow-Up Experiment**: Implement **Key-Prefix Caching / Indirect Radix-Hybrid Sort** (storing a 64-bit packed prefix alongside the record index, or using Most-Significant-Digit radix partitioning on the first $k$ characters before falling back to `NaturalMergeSort`) to reduce $L_{\text{avg}}$ on `LONG_COMMON_PREFIX` datasets.
