# Algorithm Design Document — Case Study No. 140: Sorting with Expensive Comparisons

## 1. Problem Definition

Given an array of $n$ structured records $R[0 \dots n-1]$, where each record $r_i = (\text{id}_i, \text{key}_i, \text{payload}_i)$ carries a long string key $\text{key}_i \in \Sigma^*$ (for example, 100–1,040 characters with long shared prefixes), produce a permutation $R'[0 \dots n-1]$ ordered non-decreasingly by $\text{key}_i$ under standard lexicographical order.

In workloads where key comparisons dominate runtime (e.g., long strings with shared prefixes or multi-field composite keys), two algorithms with identical $O(n \log n)$ asymptotic comparison counts can exhibit markedly different wall-clock times, memory footprints, and cache behaviors due to:
1. **Constant-factor differences in comparison counts** ($\approx n \log_2 n$ for Merge Sort vs. $\approx 1.39\,n \log_2 n$ for Quicksort vs. $\approx 2\,n \log_2 n$ for Heap Sort).
2. **Data movement / swap patterns** (sequential array writes in Merge Sort vs. random-access swaps in Heap Sort).
3. **Auxiliary allocations and cache locality** (a single pre-allocated scratch buffer vs. in-place tree sifting).

## 2. Input/Output Formats, Constraints, and Assumptions

- **Input Format**:
  - In-memory: `SortableRecord[]` where each element is non-null with `id >= 0`, `key != null`, `payload != null`.
  - On-disk (`testdata/*.tsv`): UTF-8 tab-separated values with header `id\tkey\tpayload` and escaped control characters (`\t`, `\n`, `\r`, `\\`).
- **Output Format**:
  - `SortResult(algorithmName, stable, sortedRecords, metrics)` where `sortedRecords` is a newly allocated array of length $n$ and `metrics` records exact `comparisons`, `charComparisons`, `moves`, `swaps`, `auxiliaryAllocations`, `auxiliaryBytesEstimated`, and `elapsedNanos`.
- **Constraints**:
  - $0 \le n \le 10^6$ (benchmarked up to $n = 16{,}000$ across 6 distributions).
  - Input array must remain **unmodified** after `sort(input)` returns.
  - Reject `null` arrays, `null` elements, negative IDs, or malformed TSV rows with `IllegalArgumentException`.
- **Assumptions**:
  - String keys are compared lexicographically by UTF-16 code units (`String.compareTo` semantics).
  - Records are reference types in the JVM; moving a record copies an 8-byte reference, whereas comparing two keys may inspect up to $\min(|\text{key}_a|, |\text{key}_b|)$ characters.
  - Quicksort uses a **deterministic median-of-three** pivot policy (no PRNG), making all comparison and move counts 100% reproducible.

## 3. Formal Correctness Invariants

Every sorting execution is verified against five invariants by `SortValidator`:
1. **Length & Non-Null Preservation**: $|R'| = |R|$ and $\forall i \in [0, n-1],\; R'[i] \neq \text{null}$.
2. **Non-Decreasing Order**: $\forall i \in [0, n-2],\; R'[i].\text{key} \le R'[i+1].\text{key}$.
3. **Multiset (Permutation) Preservation**: For every distinct record $x$, $\text{count}(x, R') = \text{count}(x, R)$.
4. **Stability (for stable algorithms)**: $\forall i \in [0, n-2],\; R'[i].\text{key} = R'[i+1].\text{key} \implies R'[i].\text{id} < R'[i+1].\text{id}$.
5. **Input Immutability & Oracle Agreement**: Caller's original `input` array equals its pre-sort snapshot, and $R'[i].\text{key} = \text{Oracle}[i].\text{key}$ for all $i$, where `Oracle` is `Arrays.sort(input.clone())`.

## 4. Hand-Worked Example ($n = 8$)

Consider 8 records with a shared 11-character prefix `PREFIX_000_` and duplicate key `ALPHA`:

| Index (`id`) | Key | Payload |
|---:|---|---|
| 0 | `PREFIX_000_DELTA` | `first-delta` |
| 1 | `PREFIX_000_ALPHA` | `first-alpha` |
| 2 | `PREFIX_000_CHARLIE` | `first-charlie` |
| 3 | `PREFIX_000_ALPHA` | `second-alpha` |
| 4 | `PREFIX_000_BRAVO` | `first-bravo` |
| 5 | `PREFIX_000_ALPHA` | `third-alpha` |
| 6 | `PREFIX_000_ECHO` | `first-echo` |
| 7 | `PREFIX_000_BRAVO` | `second-bravo` |

- **Expected key order**: `ALPHA, ALPHA, ALPHA, BRAVO, BRAVO, CHARLIE, DELTA, ECHO`.
- **Stable algorithms** (`InsertionSort`, `MergeSort`, `NaturalMergeSort`) preserve `ALPHA` order `[id=1, id=3, id=5]` and `BRAVO` order `[id=4, id=7]`.
- **Unstable algorithms** (`QuickSort`, `HeapSort`) produce the same sorted keys, but reorder equal-key ties (e.g., `QuickSort`: `[id=5, id=1, id=3]`, `HeapSort`: `[id=5, id=3, id=1]`).

## 5. Pseudocode

### 5.1 Baseline: Insertion Sort
```text
INSERTION-SORT(A):
  for i = 1 to A.length - 1:
    key = A[i]
    j = i - 1
    while j >= 0 and COMPARE(A[j], key) > 0:
      A[j + 1] = A[j]
      j = j - 1
    if j + 1 != i:
      A[j + 1] = key
```

### 5.2 Primary 1: Top-Down Merge Sort (Reusable Buffer)
```text
MERGE-SORT(A):
  scratch = new array[A.length]
  SORT-RANGE(A, scratch, 0, A.length - 1)

SORT-RANGE(A, scratch, left, right):
  if left >= right: return
  mid = left + (right - left) / 2
  SORT-RANGE(A, scratch, left, mid)
  SORT-RANGE(A, scratch, mid + 1, right)
  if COMPARE(A[mid], A[mid + 1]) <= 0: return
  MERGE(A, scratch, left, mid, right)
```

### 5.3 Primary 2: Deterministic Median-of-Three Quicksort (Hoare)
```text
QUICKSORT(A, low, high):
  while low < high:
    if high - low == 1:
      if COMPARE(A[low], A[high]) > 0: SWAP(A, low, high)
      return
    mid = low + (high - low) / 2
    sort3(A[low], A[mid], A[high])   // median placed at A[mid]
    pivot = A[mid]
    i = low - 1; j = high + 1
    loop:
      repeat i = i + 1 until COMPARE(A[i], pivot) >= 0
      repeat j = j - 1 until COMPARE(A[j], pivot) <= 0
      if i >= j: split = j; break
      SWAP(A, i, j)
    // Tail-call elimination on larger side
    if split - low < high - (split + 1):
      QUICKSORT(A, low, split); low = split + 1
    else:
      QUICKSORT(A, split + 1, high); high = split
```

### 5.4 Primary 3: Bottom-Up Heap Sort
```text
HEAP-SORT(A):
  n = A.length
  for i = floor(n/2) - 1 down to 0:
    SIFT-DOWN(A, i, n)
  for end = n - 1 down to 1:
    SWAP(A, 0, end)
    SIFT-DOWN(A, 0, end)
```

### 5.5 Alternative / Optimized: Natural Merge Sort with Binary Insertion
```text
NATURAL-MERGE-SORT(A):
  // 1. Partition A into natural ascending runs (reversing strictly descending runs)
  // 2. Extend runs shorter than MIN_RUN=32 using Binary Insertion Sort
  // 3. Allocate single scratch[n] buffer if runCount > 1
  // 4. Pairwise merge adjacent runs bottom-up, skipping already-ordered pairs
```

## 6. Complexity & Decision-Tree Analysis

By the comparison-sort decision-tree lower bound, any deterministic comparison sort distinguishing $n!$ permutations requires at least $\lceil \log_2(n!) \rceil \approx n \log_2 n - 1.4427\,n$ comparisons in the worst case. If each comparison inspects $L$ characters on average (where $L$ can exceed $1{,}000$ for shared prefixes), total character work is $\Theta(L \cdot C(n))$, making comparison count $C(n)$ the dominant cost factor.

| Algorithm | Role | Best Comparisons | Average Comparisons | Worst Comparisons | Moves (Avg) | Aux Space | Stable |
|---|---|---:|---:|---:|---:|---:|:---:|
| `InsertionSort` | Baseline | $n - 1$ | $\approx n^2 / 4$ | $\approx n^2 / 2$ | $\approx n^2 / 4$ | $O(1)$ | Yes |
| `MergeSort` | Primary 1 | $\approx \frac{1}{2} n \log_2 n$ | $\approx n \log_2 n - 1.26 n$ | $\le n \lceil \log_2 n \rceil$ | $\approx 2 n \log_2 n$ | $O(n)$ | Yes |
| `QuickSort` | Primary 2 | $\approx n \log_2 n$ | $\approx 1.19 n \log_2 n$ (med-3) | $\Theta(n^2)$ | $\approx 0.6 n \log_2 n$ | $O(\log n)$ | No |
| `HeapSort` | Primary 3 | $\Theta(n \log n)$ | $\approx 2 n \log_2 n$ | $\approx 2 n \log_2 n$ | $\approx 3 n \log_2 n$ | $O(1)$ | No |
| `NaturalMergeSort` | Alternative | $n - 1$ | $\le n \log_2 n$ | $\le n \log_2 n$ | $\le 2 n \log_2 n$ | $O(n)$ | Yes |

**Correctness Reasoning**:
- `InsertionSort` maintains the loop invariant that `A[0..i-1]` is sorted and contains the original elements of `A[0..i-1]`.
- `MergeSort` and `NaturalMergeSort` rely on the merge invariant: merging two sorted subarrays by always taking the smaller head (and left head on equality) yields a sorted, stable union. Reversing a *strictly* descending run (`<`) preserves stability because no equal keys exist inside the reversed run.
- `QuickSort` maintains the Hoare partition invariant: all elements in `A[low..split]` are $\le \text{pivot}$ and all elements in `A[split+1..high]` are $\ge \text{pivot}$, with $low \le split < high$, guaranteeing termination.
- `HeapSort` maintains the max-heap property $A[\text{parent}] \ge A[\text{child}]$ during Floyd's $O(n)$ heapify and after each root extraction.
