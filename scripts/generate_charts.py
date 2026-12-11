#!/usr/bin/env python3
"""Generate publication-quality benchmark charts from results/raw_benchmarks.csv."""

import csv
import math
import os
from collections import defaultdict
import statistics

os.environ.setdefault("MPLCONFIGDIR", "/tmp/matplotlib_cache")
import matplotlib.pyplot as plt

CSV_PATH = "results/raw_benchmarks.csv"
CHART_DIR = "results/charts"

ALGO_ORDER = [
    "InsertionSort",
    "MergeSort",
    "QuickSort",
    "HeapSort",
    "NaturalMergeSort",
]

COLORS = {
    "InsertionSort": "#7f8c8d",
    "MergeSort": "#1f77b4",
    "QuickSort": "#d62728",
    "HeapSort": "#ff7f0e",
    "NaturalMergeSort": "#2ca02c",
}


def load_data():
    # (dist, size, algo) -> list of dicts
    grouped = defaultdict(list)
    with open(CSV_PATH, newline="", encoding="utf-8") as f:
        reader = csv.DictReader(f)
        for row in reader:
            key = (row["distribution"], int(row["size"]), row["algorithm"])
            grouped[key].append({
                "elapsed_ms": float(row["elapsed_ms"]),
                "comparisons": int(row["comparisons"]),
                "char_comparisons": int(row["char_comparisons"]),
                "moves": int(row["moves"]),
            })
    return grouped


def plot_comparisons_vs_n(grouped):
    fig, axes = plt.subplots(1, 2, figsize=(13, 5.2), dpi=160)
    dists = [("RANDOM", "Random Keys (64-char prefix)"),
             ("MEDIAN_OF_THREE_KILLER", "Adversarial Median-of-Three Killer")]

    for ax, (dist, title) in zip(axes, dists):
        sizes = sorted({s for (d, s, _) in grouped if d == dist})
        for algo in ALGO_ORDER:
            xs, ys = [], []
            for s in sizes:
                rows = grouped.get((dist, s, algo))
                if rows:
                    xs.append(s)
                    ys.append(rows[0]["comparisons"])
            if xs:
                ax.plot(xs, ys, marker="o", linewidth=2, label=algo, color=COLORS[algo])

        # Theoretical information-theoretic lower bound ~ n log2(n) - 1.44 n
        lb_y = [max(1, s * math.log2(s) - 1.4427 * s) for s in sizes]
        ax.plot(sizes, lb_y, linestyle="--", color="black", linewidth=1.3, label="Info-Theoretic LB (~log2(n!))")

        ax.set_title(title, fontsize=11, fontweight="bold")
        ax.set_xlabel("Input Size (n)")
        ax.set_ylabel("Key Comparisons")
        ax.set_xscale("log", base=2)
        ax.set_yscale("log", base=10)
        ax.grid(True, which="both", linestyle=":", alpha=0.5)
        ax.legend(fontsize=8)

    fig.suptitle("Key Comparisons vs. Input Size (Log-Log Scale)", fontsize=13, fontweight="bold")
    fig.tight_layout()
    fig.savefig(os.path.join(CHART_DIR, "comparisons_vs_n.png"))
    plt.close(fig)


def plot_runtime_vs_n(grouped):
    fig, axes = plt.subplots(1, 2, figsize=(13, 5.2), dpi=160)
    dists = [("RANDOM", "Random Keys (64-char prefix)"),
             ("LONG_COMMON_PREFIX", "Expensive Comparisons (1024-char shared prefix)")]

    for ax, (dist, title) in zip(axes, dists):
        sizes = sorted({s for (d, s, _) in grouped if d == dist})
        for algo in ALGO_ORDER:
            xs, ys = [], []
            for s in sizes:
                rows = grouped.get((dist, s, algo))
                if rows:
                    xs.append(s)
                    ys.append(statistics.median(r["elapsed_ms"] for r in rows))
            if xs:
                ax.plot(xs, ys, marker="s", linewidth=2, label=algo, color=COLORS[algo])

        ax.set_title(title, fontsize=11, fontweight="bold")
        ax.set_xlabel("Input Size (n)")
        ax.set_ylabel("Median Elapsed Time (ms)")
        ax.set_xscale("log", base=2)
        ax.set_yscale("log", base=10)
        ax.grid(True, which="both", linestyle=":", alpha=0.5)
        ax.legend(fontsize=8)

    fig.suptitle("Median Wall-Clock Runtime vs. Input Size", fontsize=13, fontweight="bold")
    fig.tight_layout()
    fig.savefig(os.path.join(CHART_DIR, "runtime_vs_n.png"))
    plt.close(fig)


def plot_distribution_breakdown(grouped, target_n=4000):
    dists = [
        "RANDOM",
        "SORTED",
        "REVERSE_SORTED",
        "MANY_EQUAL_KEYS",
        "LONG_COMMON_PREFIX",
        "MEDIAN_OF_THREE_KILLER",
    ]
    fig, ax = plt.subplots(figsize=(13, 5.5), dpi=160)
    x_positions = list(range(len(dists)))
    bar_width = 0.15

    for idx, algo in enumerate(ALGO_ORDER):
        offsets = [x + (idx - 2) * bar_width for x in x_positions]
        heights = []
        for dist in dists:
            rows = grouped.get((dist, target_n, algo))
            heights.append(rows[0]["comparisons"] if rows else 0)
        ax.bar(offsets, heights, width=bar_width, label=algo, color=COLORS[algo])

    ax.set_xticks(x_positions)
    ax.set_xticklabels([d.replace("_", "\n") for d in dists], fontsize=8.5)
    ax.set_yscale("log", base=10)
    ax.set_ylabel("Key Comparisons (log10 scale)")
    ax.set_title(f"Comparison Count Across Input Distributions (n = {target_n})", fontsize=12, fontweight="bold")
    ax.grid(True, axis="y", linestyle=":", alpha=0.5)
    ax.legend(fontsize=8.5, ncol=5, loc="upper center", bbox_to_anchor=(0.5, 1.02))
    fig.tight_layout()
    fig.savefig(os.path.join(CHART_DIR, "distribution_breakdown.png"))
    plt.close(fig)


def main():
    os.makedirs(CHART_DIR, exist_ok=True)
    grouped = load_data()
    plot_comparisons_vs_n(grouped)
    plot_runtime_vs_n(grouped)
    plot_distribution_breakdown(grouped, target_n=4000)
    print(f"Generated 3 charts in {CHART_DIR}/")


if __name__ == "__main__":
    main()
