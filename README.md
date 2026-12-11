# DSA-2 Case Study No. 140: Sorting with Expensive Comparisons

A modular Java project investigating **Merge Sort**, **Quicksort** (deterministic median-of-three), **Heap Sort**, **Insertion Sort** (baseline), and **Natural Merge Sort** (run-aware alternative with binary insertion) on datasets with expensive string-key comparisons.

## Project Structure

```text
DSA-2 Project/
├── pom.xml                                 # Maven build & JUnit 6 configuration
├── run.sh                                  # One-command javac/java runner (no Maven required)
├── src/
│   ├── main/java/com/dsa2/sorting/
│   │   ├── model/                          # SortableRecord, InstrumentationMetrics, SortResult
│   │   ├── core/                           # SortAlgorithm, InstrumentedComparator, 5 algorithms, MergeHelper
│   │   ├── data/                           # InputDistribution, DatasetGenerator, DatasetIO
│   │   ├── validation/                     # SortValidator (5 invariants + Arrays.sort oracle), ValidationReport
│   │   └── benchmark/                      # BenchmarkConfig, BenchmarkRunner, StatisticsSummary, Main
│   └── test/java/com/dsa2/sorting/
│       └── SortingSuiteTest.java           # Normal, boundary, adversarial, stability, and invalid-input tests
├── scripts/
│   └── generate_charts.py                  # Generates PNG charts from results/raw_benchmarks.csv
├── testdata/                               # Reproducible TSV inputs, expected outputs, and malformed sample
├── results/                                # Raw CSV, Markdown summary table, and PNG charts
└── docs/                                   # Algorithm design doc, analytical report, and 4-slide presentation
```

## Build & Run Instructions

### Option 1: Using `run.sh` (Direct `javac` / `java`)
```bash
./run.sh --demo         # Readable live demo: input, sorted output, and algorithm metrics
./run.sh --validate     # Readable correctness summary across all algorithms and distributions
./run.sh --benchmark    # Live progress and benchmark highlights; also writes CSV/Markdown files
./run.sh --all          # Runs the demo, exports testdata, validates, then benchmarks
./run.sh --export-tests # Writes reproducible testdata/*.tsv files
```

For a short examiner presentation, run `./run.sh --demo` first, then `./run.sh --validate`. Run `./run.sh --benchmark` when you have time to show the performance comparison; it prints a compact table for the largest input and saves the full results under `results/`.

### Option 2: Using Maven
```bash
mvn compile
mvn test
mvn exec:java -Dexec.mainClass="com.dsa2.sorting.benchmark.Main" -Dexec.args="--all"
```

### Generating Charts
```bash
python3 scripts/generate_charts.py
```

## Deliverables
- **File-by-File Code Walkthrough**: [docs/code_walkthrough_script.md](docs/code_walkthrough_script.md)
- **Plain-Language Project Guide**: [docs/project_explained.md](docs/project_explained.md)
- **Examiner Presentation Script**: [docs/examiner_presentation_script.md](docs/examiner_presentation_script.md)
- **Algorithm Design Document**: [docs/algorithm_design.md](docs/algorithm_design.md)
- **Analytical Report**: [docs/analytical_report.md](docs/analytical_report.md)
- **4-Slide Presentation**: [docs/presentation.md](docs/presentation.md)
- **Benchmark Summary Table**: [results/summary_table.md](results/summary_table.md)
- **Raw Measurements**: [results/raw_benchmarks.csv](results/raw_benchmarks.csv)
- **Charts**: `results/charts/comparisons_vs_n.png`, `results/charts/runtime_vs_n.png`, `results/charts/distribution_breakdown.png`

## Quick Presentation One-Liners
- **Project:** “We compare sorting algorithms when records have long string keys that are costly to compare.”
- **How it works:** “We generate different input patterns, run each algorithm, and measure comparisons, moves, and time.”
- **Correctness:** “We check that every result is sorted correctly and preserves the required records and stability.”
- **Main result:** “Natural Merge Sort performed especially well when comparisons were expensive or the input already contained ordered runs.”
- **Key insight:** “Quick Sort moved fewer records than Merge Sort on random data, but its extra comparisons still made it slower.”
- **Demo:** “I’ll show the sorting output first, then the validation results and benchmark comparison.”
- **Conclusion:** “The best algorithm depends on the input, and comparison cost can matter more than the number of moves.”

1. Insertion Sort
Input: [40, 20, 10, 50, 30]



2. Merge Sort
Input: [35, 15, 45, 5, 25]
Initial:  [35, 15, 45, 5, 25]

Divide:
         [35, 15]       [45, 5, 25]
         [35] [15]      [45] [5, 25]
                              [5] [25]

Merge:
         [15, 35]       [5, 25]
                        [5, 25, 45]

Final Merge:
         [5, 15, 25, 35, 45]

Sorted:  [5, 15, 25, 35, 45]


3. Quick Sort
Input: [50, 20, 40, 10, 30]

Pivot rule: Always choose the last element as pivot.
Initial: [50, 20, 40, 10, 30]

Pivot = 30

After partition:
         [20, 10, 30, 50, 40]

Left side:  [20, 10]
Pivot = 10
         [10, 20]

Right side: [50, 40]
Pivot = 40
         [40, 50]

Sorted: [10, 20, 30, 40, 50]


4. Heap Sort
Input: [15, 40, 10, 50, 30]

Rule: Build a Max Heap.
Initial:       [15, 40, 10, 50, 30]

Build Max Heap:
               [50, 40, 10, 15, 30]

Remove 50:
               [40, 30, 10, 15 | 50]

Remove 40:
               [30, 15, 10 | 40, 50]

Remove 30:
               [15, 10 | 30, 40, 50]

Remove 15:
               [10 | 15, 30, 40, 50]

Sorted:        [10, 15, 30, 40, 50]