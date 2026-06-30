# Sorting Algorithm Benchmark

A Java benchmarking harness that empirically measures and compares two sorting algorithms — **insertion sort** (Θ(n²)) and **merge sort** (Θ(n log n)) — and a Swing report viewer that presents the results. The project pairs a careful measurement methodology with an analysis that checks the measured behaviour against the textbook asymptotics.

The emphasis here is **doing benchmarking correctly**: JVM warm-up, a fixed critical operation counted identically for both algorithms, nanosecond timing, correctness verification on every run, and reproducible data via a fixed seed.

---

## What it does

Two small programs:

1. **`BenchmarkSorts`** — generates random integer arrays at **12 evenly-spaced sizes** (1,000 → 12,000), runs **40 trials per size on identical data** for each algorithm, and writes two space-delimited data files (one per algorithm). For every run it records the number of **comparisons** (the critical operation) and the **wall-clock time in nanoseconds**, and verifies the array is actually sorted — throwing `UnsortedException` if not.
2. **`ReportViewer`** — opens a data file through a `JFileChooser` and displays a five-column `JTable`: data-set size, average comparison count, its coefficient of variance, average time, and its coefficient of variance.

| `ReportViewer` on the insertion-sort data | …on the merge-sort data |
|---|---|
| ![insertion report](docs/report_insertion.png) | ![merge report](docs/report_merge.png) |

## Doing the measurement right

- **JVM warm-up.** HotSpot starts methods interpreted and only JIT-compiles them once they are "hot." Timing before that happens produces wild outliers, so the benchmark runs each sort 50 times on a warm-up array before any measurement begins.
- **A single critical operation.** Both algorithms count *element comparisons* — the operation the textbook analysis is based on — so the counts are directly comparable.
- **Fair, paired data.** Within each trial both algorithms sort the *same* random array (merge sort gets a defensive clone), and a fixed RNG seed makes the whole experiment reproducible byte-for-byte.
- **Correctness as part of the benchmark.** Every sorted result is verified; a wrong sort throws rather than silently contributing a bogus timing.

## What the data shows

Running the benchmark produces the two data files in [`data/`](data/). Analysing them:

**Comparison counts track the asymptotics almost exactly.** Insertion sort's average comparison count matches the average-case prediction of n²/4 to within ~0.1% at every size; merge sort tracks n·log₂n.

![comparisons](docs/chart_comparisons.png)

| n | Insertion (measured) | Predicted n²/4 | Merge (measured) |
|---|---|---|---|
| 1,000 | 249,930 | 250,000 | 8,705 |
| 6,000 | 9,010,991 | 9,000,000 | 67,830 |
| 12,000 | 35,982,190 | 36,000,000 | 147,688 |

From n = 1,000 to n = 12,000 (a 12× size increase) insertion sort's count grows 144× (= 12²) while merge sort's grows ~17× — exactly the Θ(n²) vs Θ(n log n) split.

**Execution time shows the same shape**, with a smaller gap because merge sort does more work per comparison (auxiliary-array writes, recursion overhead):

![times](docs/chart_times.png)

**The coefficient of variance tells a methodology story.** The *count* CoV is tiny (<2% for insertion, <0.25% for merge) — the algorithms are essentially deterministic in their comparison work on random input. The *time* CoV is much larger (10–30%), which is the unavoidable noise of measuring on a real JVM/OS. In other words: the algorithms are data-insensitive; the measurement environment is not.

![coefficient of variance](docs/chart_cov.png)

A fuller write-up — pseudocode, Big-Θ derivation, the critical-operation justification, and the predicted-vs-measured comparison — is in **[docs/analysis.md](docs/analysis.md)**.

## Design

A small inheritance hierarchy keeps the timing/counting infrastructure out of the sort code:

```
AbstractSort  (abstract)         startSort / endSort / incrementCount / getCount / getTime
 ├── InsertionSort                sort()  — counts inner-loop comparisons
 └── MergeSort                    sort()  — counts merge-step comparisons
UnsortedException                 thrown when a sort produces an unsorted array
BenchmarkSorts                    the benchmark driver (Program 1)
ReportViewer                      JFileChooser + JTable report (Program 2)
```

## Build & run

Requires a JDK (8 or later).

```bash
cd src
javac *.java

java BenchmarkSorts     # ~9 s; regenerates insertion_sort_data.txt and merge_sort_data.txt
java ReportViewer       # opens a file chooser; pick a .txt to see the JTable report
```

Pre-generated data files are included in [`data/`](data/) so you can run `ReportViewer` without running the benchmark first.

## Repository layout

```
sorting-benchmark/
├── src/                 # 6 Java source files
│   ├── AbstractSort.java
│   ├── InsertionSort.java
│   ├── MergeSort.java
│   ├── UnsortedException.java
│   ├── BenchmarkSorts.java    # Program 1: the benchmark
│   └── ReportViewer.java      # Program 2: the JTable report
├── data/                # sample benchmark output (12 sizes × 40 trials)
├── docs/
│   ├── analysis.md      # the empirical study
│   └── *.png            # charts and report screenshots
├── LICENSE
└── README.md
```

## References

Insertion sort and merge sort follow the standard presentations in Cormen, Leiserson, Rivest & Stein, *Introduction to Algorithms* (3rd ed.).

## Author

**Eyob Gebreselassie** · Licensed under the [MIT License](LICENSE).
