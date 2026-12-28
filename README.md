# Sorting with Expensive Comparisons (DSA-2 Case Study No. 140)

> **School of Future Tech — ITM Skills University**  
> **Subject:** Data Structures & Algorithms – II (DSA-2) | **Semester:** III | **Academic Year:** 2025–2029  
> **Author:** Subrata Bhaktipad Panda (`150096725110`)

An empirical, instrumented Java study comparing **Merge Sort**, **Quicksort** (deterministic median-of-three), **Heap Sort**, **Insertion Sort** (baseline), and **Natural Merge Sort** (adaptive run-aware alternative with binary insertion) on records with long string keys where comparisons dominate execution cost.

---

## Problem Statement & Objectives

When sorting records keyed by long strings with extended shared prefixes (e.g., URLs, file paths, composite keys), two $O(n \log n)$ algorithms can exhibit markedly different runtimes due to constant-factor differences in key comparisons, character-level prefix scans, data movement, auxiliary allocations, and cache locality.

This project addresses Case Study No. 140 by:
1. Formalizing input/output contracts, assumptions, and **five correctness invariants** verified against an independent `Arrays.sort` oracle.
2. Separating **key comparisons**, **character comparisons**, **element moves**, **swaps**, **auxiliary heap allocations**, and **wall-clock nanoseconds**.
3. Using a **deterministic median-of-three** pivot policy in Quicksort (with tail-call elimination) so all results are 100% reproducible.
4. Benchmarking across **six distributions** (`RANDOM`, `SORTED`, `REVERSE_SORTED`, `MANY_EQUAL_KEYS`, `LONG_COMMON_PREFIX`, `MEDIAN_OF_THREE_KILLER`) at sizes $n \in \{250, 1{,}000, 4{,}000, 16{,}000\}$.

---

## Algorithms Implemented

| Algorithm | Role | Best Case | Average Case | Worst Case | Aux Space | Stable |
|---|---|---:|---:|---:|---:|:---:|
| **Insertion Sort** | Baseline / Direct | $O(n)$ | $O(n^2)$ | $O(n^2)$ | $O(1)$ | Yes |
| **Merge Sort** | Primary 1 (1 scratch buffer) | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $O(n)$ | Yes |
| **Quick Sort** | Primary 2 (Median-of-3 Hoare) | $O(n \log n)$ | $O(n \log n)$ | $O(n^2)$ | $O(\log n)$ stack | No |
| **Heap Sort** | Primary 3 (Floyd bottom-up) | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $\Theta(n \log n)$ | $O(1)$ | No |
| **Natural Merge Sort** | Optimized Alternative (MinRun + Binary Insertion) | $O(n)$ | $O(n \log n)$ | $O(n \log n)$ | $O(n)$ | Yes |

---

## Key Empirical Findings ($n = 16{,}000$)

- **Comparisons dominate over swaps**: On `RANDOM`, `QuickSort` performs $2.48\times$ fewer moves than `MergeSort` ($171{,}408$ vs. $425{,}106$), yet is $16.6\%$ slower ($38.901\text{ ms}$ vs. $33.349\text{ ms}$) because it executes $+39.4\%$ more comparisons ($297{,}842$ vs. $213{,}604$).
- **Why wall-clock time alone misleads**: On `LONG_COMMON_PREFIX` (1,024-char shared prefix), `MergeSort` executes virtually the same key comparisons as on `RANDOM` ($213{,}887$ vs. $213{,}604$), yet runtime jumps **$13.5\times$** ($33.349\text{ ms} \rightarrow 451.073\text{ ms}$) due to $219.4\text{M}$ character comparisons.
- **Adaptive winner**: `NaturalMergeSort` achieves the lowest comparison counts across all six distributions, preserves stability, and resolves `SORTED`, `REVERSE_SORTED`, and `MEDIAN_OF_THREE_KILLER` in $O(n)$ comparisons ($9.562\text{ ms}$ vs. `QuickSort`'s $198.207\text{ ms}$ on the killer input).

---

## Project Structure

```text
DSA-2-Project/
├── pom.xml                                 # Maven build & JUnit 6 configuration
├── run.sh                                  # One-command javac/java runner
├── src/
│   ├── main/java/com/dsa2/sorting/
│   │   ├── model/                          # SortableRecord, InstrumentationMetrics, SortResult
│   │   ├── core/                           # SortAlgorithm, InstrumentedComparator, 5 sorters, MergeHelper
│   │   ├── data/                           # InputDistribution, DatasetGenerator, DatasetIO
│   │   ├── validation/                     # SortValidator (5 invariants + Arrays.sort oracle)
│   │   └── benchmark/                      # BenchmarkConfig, BenchmarkRunner, StatisticsSummary, Main
│   └── test/java/com/dsa2/sorting/
│       └── SortingSuiteTest.java           # Boundary, adversarial, stability, and invalid-input tests
├── scripts/
│   ├── generate_charts.py                  # Generates PNG charts from results/raw_benchmarks.csv
│   └── export_pdfs.py                      # Exports deliverables to docs/pdf/
├── testdata/                               # Reproducible TSV inputs, expected outputs, malformed sample
├── results/                                # Raw CSV, summary table, and PNG charts
└── docs/pdf/                               # Final submission PDFs
```

---

## Build & Run Instructions

### Quick Start (`run.sh`)
```bash
./run.sh --all          # Runs n=8 demo, exports testdata/, validates all invariants, runs benchmarks
./run.sh --demo         # Runs n=8 hand-worked example showing comparisons, moves, and stability
./run.sh --validate     # Verifies all 5 invariants across all distributions and sizes
./run.sh --benchmark    # Runs 2 warmup + 7 measured trials per cell -> results/
./run.sh --export-tests # Writes reproducible testdata/*.tsv files
```

### Using Maven
```bash
mvn compile
mvn test
mvn exec:java -Dexec.mainClass="com.dsa2.sorting.benchmark.Main" -Dexec.args="--all"
```

### Regenerating Charts
```bash
python3 scripts/generate_charts.py
```

---

## Deliverables

- **Main Project Report**: [docs/pdf/document.pdf](docs/pdf/document.pdf)
- **4-Slide Presentation**: [docs/pdf/presentation_slides.pdf](docs/pdf/presentation_slides.pdf)
- **Algorithm Design Document**: [docs/pdf/algorithm_design.pdf](docs/pdf/algorithm_design.pdf)
- **Analytical Report**: [docs/pdf/analytical_report.pdf](docs/pdf/analytical_report.pdf)
- **Benchmark Summary Table**: [docs/pdf/benchmark_summary_table.pdf](docs/pdf/benchmark_summary_table.pdf) | [results/summary_table.md](results/summary_table.md)
- **Raw Benchmark Data**: [results/raw_benchmarks.csv](results/raw_benchmarks.csv)
- **Charts**: [comparisons_vs_n.png](results/charts/comparisons_vs_n.png), [runtime_vs_n.png](results/charts/runtime_vs_n.png), [distribution_breakdown.png](results/charts/distribution_breakdown.png)
