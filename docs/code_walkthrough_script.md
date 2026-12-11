# Code Walkthrough Script

Use this after the live demo if the examiner asks how the project is organized. It explains the files by responsibility instead of reading every line aloud. Approximate time: **6–8 minutes**.

## Start with the project flow

> I’ll explain the code in the same order the program uses it. `Main` chooses what to run. The data classes provide records and input. Each sorting class sorts a copy and records its work. The validator checks the result. The benchmark runner repeats the experiment and saves the measurements.

Show the project folders and explain:

> The Java code is divided into packages so each part has one job: `model` describes records and results, `core` contains the algorithms, `data` creates and reads inputs, `validation` checks correctness, and `benchmark` runs the experiments.

## 1. Program entry and run commands

### `run.sh`

> This is the convenience script. It compiles the Java files into `target/classes`, then starts the main Java program with the option I supplied, such as `--demo` or `--benchmark`.

### `pom.xml`

> This is the Maven build configuration. It says which Java version and test dependency the project uses, and configures compilation and test execution.

### `src/main/java/com/dsa2/sorting/benchmark/Main.java`

> This is the command-line entry point. It reads the selected mode and calls the demo, dataset export, validation, or benchmark code. The demo uses eight hand-created records so the same input and equal keys are easy to discuss. It runs each algorithm, prints its measurements and tie order, and displays the sorted result.

> Each algorithm receives the same original records. The sorting interface makes a copy, so one algorithm’s changes cannot affect the next algorithm’s input.

## 2. Records and metrics

### `src/main/java/com/dsa2/sorting/model/SortableRecord.java`

> This is one item being sorted. It stores an ID, a string key, and a payload. The comparison order uses only the key; ID and payload are carried along and do not decide which record comes first.

### `src/main/java/com/dsa2/sorting/model/InstrumentationMetrics.java`

> This stores the counters for one sort: record comparisons, key characters inspected, moves, swaps, auxiliary memory estimates, and elapsed time. The algorithms update these counters while they work.

### `src/main/java/com/dsa2/sorting/model/SortResult.java`

> This packages the outcome of one run: the algorithm name, whether it is stable, the sorted copy, and its metrics.

## 3. Shared sorting code and comparison counting

### `src/main/java/com/dsa2/sorting/core/SortAlgorithm.java`

> This is the common interface all five algorithms follow. It gives each algorithm a name, a stability declaration, and the same `sort` operation. Its helper checks the input and makes the defensive copy.

### `src/main/java/com/dsa2/sorting/core/InstrumentedComparator.java`

> Every algorithm uses this comparator when it needs to decide which key comes first. It compares the two strings from left to right. Each call adds one record comparison, and each character checked adds one character comparison. It stops when characters differ or one key ends. IDs and payloads are not compared.

## 4. The five algorithm files

### `src/main/java/com/dsa2/sorting/core/InsertionSort.java`

> Insertion Sort grows a sorted section from left to right. It takes the next record and shifts larger keys right until it finds where the record belongs. It is stable because equal keys are not shifted past one another. It is simple and efficient for already sorted or very small inputs, but can do many shifts on large unsorted lists.

### `src/main/java/com/dsa2/sorting/core/MergeSort.java`

> Merge Sort divides the array into smaller sections, sorts each section, and merges them back in order. It uses the shared merge helper and a temporary array. On equal keys, it takes from the left section first, which preserves their original order and makes the sort stable.

### `src/main/java/com/dsa2/sorting/core/MergeHelper.java`

> This is the shared combining step used by Merge Sort and Natural Merge Sort. It copies a section to a temporary array, repeatedly selects the smaller front key, and writes the selected record back. It also counts those writes as moves.

### `src/main/java/com/dsa2/sorting/core/QuickSort.java`

> Quick Sort chooses a pivot, partitions records around it, and sorts the resulting sections. This implementation chooses a median from the first, middle, and last records. It is usually efficient, but can perform badly on specially constructed input. Its swaps can change the order of equal keys, so it is unstable.

### `src/main/java/com/dsa2/sorting/core/HeapSort.java`

> Heap Sort first organizes records into a heap, a structure where the largest key is at the top. It repeatedly moves that largest record to the end and restores the heap. It uses little extra memory, but swaps can reorder records with equal keys, so it is unstable.

### `src/main/java/com/dsa2/sorting/core/NaturalMergeSort.java`

> Natural Merge Sort first looks for sections that are already ascending or descending. It reverses strictly descending sections, extends short sections, then merges the sections. This can reduce work when the input already contains ordered stretches. It is stable.

## 5. Creating and reading input

### `src/main/java/com/dsa2/sorting/data/InputDistribution.java`

> This lists the six kinds of data used in the experiment: random, sorted, reverse sorted, many equal keys, long shared prefixes, and a pattern designed to challenge this Quick Sort pivot strategy.

### `src/main/java/com/dsa2/sorting/data/DatasetGenerator.java`

> This creates repeatable test data. It takes a distribution, size, and seed. The same seed makes the same dataset again, which helps keep comparisons between algorithms fair.

### `src/main/java/com/dsa2/sorting/data/DatasetIO.java`

> This reads and writes UTF-8 tab-separated files. It checks the expected `id`, `key`, `payload` header and rejects malformed rows. The same code handles the reproducible example datasets.

## 6. Checking correctness

### `src/main/java/com/dsa2/sorting/validation/SortValidator.java`

> This checks that the output has the right number of records, is sorted by key, preserves every input record, keeps equal-key order for algorithms that claim stability, agrees with Java’s built-in sort by key, and leaves the caller’s input unchanged.

### `src/main/java/com/dsa2/sorting/validation/ValidationReport.java`

> This holds the validator’s outcome. It reports PASS when there are no problems, or lists the violations when a check fails.

### `src/test/java/com/dsa2/sorting/SortingSuiteTest.java`

> These are automated tests for boundary inputs, all data patterns, stability behavior, long-prefix comparison counts, the Quick Sort stress pattern, sorted-input behavior, and invalid inputs. They check the project’s expected behavior during development.

## 7. Running and summarizing the experiment

### `src/main/java/com/dsa2/sorting/benchmark/BenchmarkConfig.java`

> This sets up the benchmark: the input sizes, two warmup runs, seven measured runs, seed, input patterns, and the size limit for unsorted Insertion Sort runs.

### `src/main/java/com/dsa2/sorting/benchmark/StatisticsSummary.java`

> This calculates summary statistics from the measured times, including the median, mean, percentiles, and spread. The terminal uses the median because it is less affected by one unusually slow run.

### `src/main/java/com/dsa2/sorting/benchmark/BenchmarkRunner.java`

> This is the experiment coordinator. For each input pattern, size, and algorithm, it generates the data, performs warmups and measured runs, validates each result, prints progress, and writes raw measurements plus a Markdown summary.

## 8. Other scripts and generated files

### `scripts/generate_charts.py`

> This Python script reads the raw benchmark CSV and creates three charts: comparisons as size grows, runtime as size grows, and comparison counts across data patterns.

### `testdata/`

> These TSV files are sample inputs and expected outputs: a normal example, empty and single-record edge cases, adversarial patterns, and a malformed file for error handling.

### `results/raw_benchmarks.csv`

> This is the detailed measurement data. Each row is one measured trial for one algorithm, input pattern, and size. It is useful for further analysis but not the easiest file to present directly.

### `results/summary_table.md`

> This is the readable benchmark summary. It groups the repeated trials and reports median, mean, and 95th-percentile time, plus operation counts and correctness status.

### `results/charts/`

> These are the charts generated from the CSV to make the trends easier to see visually.

### `docs/`

> These documents provide supporting material: the algorithm design, detailed analysis, slide summary, plain-language project overview, and presentation scripts.

### `README.md`

> This is the project’s starting guide. It lists the build and run commands, explains the folder structure, and links to the project documents and results.

## Closing summary to say aloud

> The code separates the experiment into clear parts. The algorithms do the sorting; the comparator and metrics count the work; the validator checks correctness; and the benchmark runner repeats the experiment on controlled data. This lets us compare not only whether the output is correct, but also how much work each algorithm performs.

## If asked “Do I need to explain every line?”

> No. I’ll explain each component’s responsibility and then show the key method for the topic being discussed. For example, I can open `InstrumentedComparator` to show how comparisons are counted, or `NaturalMergeSort` to show how it detects existing ordered sections.
