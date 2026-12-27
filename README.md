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
│   ├── generate_charts.py                  # Generates PNG charts from results/raw_benchmarks.csv
│   └── export_pdfs.py                      # Exports submission deliverables to docs/pdf/
├── testdata/                               # Reproducible TSV inputs, expected outputs, and malformed sample
├── results/                                # Raw CSV, Markdown summary table, and PNG charts
└── docs/pdf/                               # Final submission PDFs (report, design doc, slides, tables)
```

## Build & Run Instructions

### Option 1: Using `run.sh` (Direct `javac` / `java`)
```bash
./run.sh --demo         # Live demo: input, sorted output, and algorithm metrics
./run.sh --validate     # Correctness summary across all algorithms and distributions
./run.sh --benchmark    # Benchmark sweep; writes CSV and Markdown files under results/
./run.sh --all          # Runs the demo, exports testdata, validates, then benchmarks
./run.sh --export-tests # Writes reproducible testdata/*.tsv files
```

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
- **College Project Report**: [docs/pdf/college_project_report.pdf](docs/pdf/college_project_report.pdf)
- **Algorithm Design Document**: [docs/pdf/algorithm_design.pdf](docs/pdf/algorithm_design.pdf)
- **Analytical Report**: [docs/pdf/analytical_report.pdf](docs/pdf/analytical_report.pdf)
- **4-Slide Presentation**: [docs/pdf/presentation_slides.pdf](docs/pdf/presentation_slides.pdf)
- **Benchmark Summary Table**: [docs/pdf/benchmark_summary_table.pdf](docs/pdf/benchmark_summary_table.pdf) and [results/summary_table.md](results/summary_table.md)
- **Raw Measurements**: [results/raw_benchmarks.csv](results/raw_benchmarks.csv)
- **Charts**: `results/charts/comparisons_vs_n.png`, `results/charts/runtime_vs_n.png`, `results/charts/distribution_breakdown.png`
