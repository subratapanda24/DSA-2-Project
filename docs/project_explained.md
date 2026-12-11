# The Project, in Plain Language

## In one sentence

This project tests five ways to alphabetize records when their text keys are long, and measures how much work each method does.

## What is being sorted?

Imagine a list of people with three fields:

| Field | Example | Purpose |
|---|---|---|
| ID | `12` | Remembers which record it was |
| Key | `PREFIX_000_ALICE` | The value used to decide the sort order |
| Payload | `customer-12` | Extra information that stays attached to the record |

The list is sorted using **only the key**. The ID and payload move with their record. Some keys are deliberately long or have the same beginning. Comparing `PREFIX_...ALICE` with `PREFIX_...BOB` takes more character checks than comparing words that differ at the first letter. That is the special challenge in this project.

## What question does the project answer?

> When key comparisons are costly, which sorting methods do less work, and does the answer change when the input data changes?

The project compares:

- **Insertion Sort**: takes each item and inserts it into the already ordered part. Simple and good for small or already sorted lists; can do a lot of work on large unsorted lists.
- **Merge Sort**: sorts two halves, then combines them in order. Reliable performance and stable ordering, with extra memory for combining.
- **Quick Sort**: chooses a pivot and partitions smaller and larger items around it. Often fast with few moves, but this implementation can struggle on a specially chosen input; it does not preserve the order of equal keys.
- **Heap Sort**: repeatedly moves the largest remaining item into its final place. Uses little extra memory, but may do many comparisons and does not preserve equal-key order.
- **Natural Merge Sort**: looks for ordered stretches already present in the data, then combines them. This can save work when the list is already ordered or has long ordered stretches.

These descriptions are the intuition. The terminal measurements show what happened for the actual inputs used.

## What happens when the program runs?

1. It creates or reads records.
2. A selected sorting algorithm works on its own copy, so the original input is preserved.
3. A special comparator counts each key-to-key comparison and each character examined inside those comparisons.
4. The program checks the result: records are still present, keys are in order, and the input was not changed. It also checks stability for algorithms that promise it and compares the key order with Java's built-in sort.
5. In benchmark mode, it repeats each experiment and reports the median time, which is the middle measurement after sorting the run times.

## How to read the terminal output

- **Comparisons**: how many times the algorithm compared two record keys.
- **Char cmp** / **character comparisons**: how many individual characters it had to inspect. Shared prefixes make this number large.
- **Moves**: how many record references were written into array positions. It is a count of assignments, not bytes copied.
- **Time (ms)**: measured elapsed time in milliseconds. Small runs are noisy, so use repeated benchmark medians to compare larger inputs.
- **Stable**: whether equal keys stay in their original relative order.
- **PASS**: the correctness checks succeeded for that result.
- **Median**: the middle elapsed time across the seven measured benchmark runs.

The program reports both time and operation counts because time alone does not explain why an algorithm was faster or slower.

## What do the input patterns mean?

- **Random**: keys in mixed order.
- **Sorted**: keys already in ascending order.
- **Reverse sorted**: keys in descending order.
- **Many equal keys**: many records share one of a small number of keys.
- **Long common prefix**: keys share a long beginning, so comparisons examine many characters.
- **Median-of-three killer**: a deliberately difficult pattern for this Quick Sort pivot strategy.

The same algorithm can behave differently on each pattern. That is why the experiment tests all six.

## Commands for a presentation

```bash
./run.sh --demo      # Follow one small list through all five algorithms
./run.sh --validate  # See the correctness summary
./run.sh --benchmark # See progress and performance highlights
```

`--benchmark` uses two warmup runs and seven measured runs for each combination of algorithm, input pattern, and size. It can take a while. It prints a compact comparison in the terminal and saves the full measurements to `results/raw_benchmarks.csv` and `results/summary_table.md`.

## A simple way to explain the conclusion

> There is no single winner for every kind of input. Already sorted data can make simple methods surprisingly effective, while long shared prefixes make each comparison more expensive. Natural Merge Sort can use ordered stretches it discovers in the data. By measuring both comparisons and characters examined, we can explain the runtime instead of looking at time alone.

This is the general lesson to draw from the experiment; use the benchmark output from your own run when quoting specific numbers.
