# Empirical Analysis: Insertion Sort vs Merge Sort

This document analyses the benchmark data in [`../data/`](../data/) and checks it against the theoretical running times of the two algorithms.

## The algorithms

**Insertion sort** builds the sorted output one element at a time, shifting larger elements right to open a slot for each new key.

```
for i = 1 to n-1
    key = A[i]; j = i-1
    while j >= 0 and A[j] > key      # <-- comparison counted here
        A[j+1] = A[j]; j = j-1
    A[j+1] = key
```

**Merge sort** recursively splits the array, sorts each half, and merges them.

```
mergeSort(A, lo, hi)
    if lo < hi
        mid = (lo+hi)/2
        mergeSort(A, lo, mid); mergeSort(A, mid+1, hi)
        merge(A, lo, mid, hi)     # comparison counted when both halves still have elements
```

## Big-Θ

| | Best | Average | Worst |
|---|---|---|---|
| Insertion sort | Θ(n) | Θ(n²) | Θ(n²) |
| Merge sort | Θ(n log n) | Θ(n log n) | Θ(n log n) |

On uniformly random input, insertion sort's average comparison count is about **n²/4** (the expected insertion point of the i-th key is the middle of the sorted prefix, and Σ i/2 ≈ n²/4). Merge sort performs at most **n·log₂n** comparisons.

## Critical operation

The critical operation counted for both algorithms is an **element comparison**. It is the operation the textbook running-time analysis is built on, it occurs in exactly one place in each algorithm (so the instrumentation is unambiguous), and it is independent of implementation details such as cache behaviour — so the counts compare the *algorithmic* work fairly.

## JVM warm-up

Java's HotSpot VM interprets bytecode initially and JIT-compiles a method only after it has run enough times. The first runs of a freshly launched program can be an order of magnitude slower than later runs. To prevent that from skewing the timings, `BenchmarkSorts.warmUp()` runs both sorts 50 times on a size-500 array before any measurement begins, by which point the inner loops have been compiled. Timing uses `System.nanoTime()` because at the smallest sizes a sort finishes in well under a millisecond.

## Results vs prediction

### Comparison counts

Insertion sort matches the n²/4 average-case prediction to within ~0.1% across the whole range:

| n | Predicted (n²/4) | Measured | Ratio |
|---|---|---|---|
| 1,000 | 250,000 | 249,930 | 1.000 |
| 6,000 | 9,000,000 | 9,010,991 | 1.001 |
| 12,000 | 36,000,000 | 35,982,190 | 1.000 |

Merge sort tracks n·log₂n, running slightly under the bound because comparisons are skipped whenever one half of a merge drains first:

| n | Upper bound (n log₂ n) | Measured | Ratio |
|---|---|---|---|
| 1,000 | 9,966 | 8,705 | 0.87 |
| 6,000 | 75,068 | 67,830 | 0.90 |
| 12,000 | 162,540 | 147,688 | 0.91 |

**Growth ratios.** Over a 12× increase in n, insertion sort's count grows 144× (= 12², confirming Θ(n²)) and merge sort's grows ~17× (vs the predicted 12 × log₂(12000)/log₂(1000) ≈ 16.3, confirming Θ(n log n)).

### Execution time

The time curves have the same shape as the count curves, but merge sort's advantage is smaller than its comparison advantage because it does more work *per* comparison (auxiliary-array reads/writes and recursive call overhead). Measured nanoseconds-per-comparison are roughly **1.3 ns** for insertion sort versus **~15 ns** for merge sort.

### Coefficient of variance and data sensitivity

- **Count CoV** is tiny — under 2% for insertion sort and under 0.25% for merge sort. On random input the number of comparisons is essentially a function of n alone, so both algorithms are **data-insensitive**.
- **Time CoV** is much larger (10–30%), reflecting OS scheduler jitter, garbage-collection pauses, and clock granularity. The one outlier — insertion sort at n = 1,000 with ~47% time CoV — is a measurement artifact: at that size the work takes only ~600 µs, small enough that a single context switch dominates the measurement.

## Conclusion

Merge sort wins clearly and consistently on random input for every size tested, and its margin grows with n exactly as the asymptotic analysis predicts. Insertion sort would only be preferable at very small n or on input known to be nearly sorted (its Θ(n) best case). The experiment reproduces the textbook asymptotics to within experimental noise, and the coefficient-of-variance split cleanly separates the algorithms' (deterministic) comparison work from the (noisy) wall-clock measurement environment.
