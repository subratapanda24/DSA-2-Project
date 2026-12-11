# Examiner Presentation Script — Plain Language

Approximate time: **5–7 minutes**. Keep the terminal visible and run each command when prompted.

## 1. Introduction

> Good morning. This project compares five ways to put records in order. Each record has an ID, a text key, and some extra information called a payload. The key decides the order; the ID and payload stay attached to the record.

> The interesting challenge is that some keys are long and start with the same characters. The computer may have to inspect many characters just to compare two records. I count that work as well as the time. I’ll show a small example, check that the results are correct, and then compare the algorithms on larger inputs.

## 2. Demonstrate the algorithms

Run:

```bash
./run.sh --demo
```

Say while the output is visible:

> These eight records share the beginning of their keys, and three keys end in ALPHA. Each row in the table is one sorting method. “Comparisons” means comparisons between records; “Char cmp” means individual key characters inspected; “Moves” means record references written to array positions. PASS means the output passed the correctness check.

> Here is the sorted list. Notice the ALPHA records have IDs 1, 3, and 5 in the same order as the input. That is called stability: when two records have the same key, a stable method keeps their original order. Insertion Sort, Merge Sort, and Natural Merge Sort are stable. Quick Sort and Heap Sort do not promise this.

> Character comparisons are important here because two keys can match for a long time before they differ. So two algorithms can make a similar number of record comparisons but still inspect different numbers of characters.

## 3. Show correctness

Run:

```bash
./run.sh --validate
```

Say:

> This runs the algorithms on different kinds of lists: empty or tiny lists, already sorted lists, backwards lists, lists with repeated keys, long shared prefixes, and a pattern designed to challenge Quick Sort. The program checks that records are not lost, keys are ordered, equal keys stay in order for stable methods, and the original input is unchanged. The summary tells us how many checks passed.

## 4. Explain the benchmark

Run:

```bash
./run.sh --benchmark
```

Say while progress is printed:

> For each combination of sorting method, list type, and list size, the program runs twice to warm up the Java runtime, then measures seven runs. It reports the middle time, called the median, so one unusually fast or slow run has less influence. Insertion Sort is skipped for large unsorted lists because its work grows very quickly as the list gets bigger. It is still measured on sorted lists.

When the final table appears, say:

> This table compares the methods on the largest list for each list type. There is no method that wins on every input. Natural Merge Sort can take advantage of stretches that are already ordered. Long shared beginnings make each key comparison more expensive. The specially made Quick Sort case shows that its pivot choice can matter. The counts help explain the time measurements.

> The terminal gives a compact view for the presentation. The full benchmark measurements are saved in `results/raw_benchmarks.csv`, and the readable complete summary is in `results/summary_table.md`.

## 5. Closing

> To conclude, the five methods all produce correctly sorted output, but they differ in whether they preserve the order of equal keys and in how much work they do on different inputs. Counting key comparisons and characters inspected helps explain the timing. Thank you. I’m happy to answer questions.

## Short version if time is limited

Run `./run.sh --demo`, explain the comparison and stability columns, then run `./run.sh --validate` and point out the total passed checks. Use the saved benchmark table and charts for questions about performance if there is not enough time to run the full benchmark live.
