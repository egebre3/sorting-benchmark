/**
 * File:    BenchmarkSorts.java
 * Date:    June 9, 2026
 * Author:  Eyob Gebreselassie
 * Purpose: Benchmark driver for the two sorting algorithms required by
 *          two sorting algorithms: insertion sort and merge sort.
 *
 *          For each of twelve evenly-spaced data set sizes (1000, 2000,
 *          ..., 12000) the program generates forty independent random
 *          arrays.  Each array is sorted twice - once by insertion sort
 *          and once by merge sort - on byte-identical input data, so the
 *          comparison between the two algorithms is fair.  The critical-
 *          operation count and wall-clock running time (in nanoseconds)
 *          are recorded for every run, and the results are written to two
 *          space-delimited data files, one per algorithm.
 *
 *          To minimize the well-known JVM warm-up effect that causes the
 *          first few iterations of a freshly loaded Java program to run
 *          much more slowly than later iterations, the program runs each
 *          sort fifty times at a moderate input size before any timing
 *          measurements are taken.  This causes the HotSpot just-in-time
 *          compiler to fully optimize the sort methods before they are
 *          measured, which gives stable nanosecond timings.
 *
 *          After each sort the program verifies that the array is
 *          actually in non-decreasing order; if not, an UnsortedException
 *          is thrown and the program terminates.
 *
 *          A fixed pseudo-random seed is used so that the experiment is
 *          fully reproducible.
 */
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class BenchmarkSorts {

    // ----- experiment parameters -----
    private static final int  NUM_RUNS    = 40;
    private static final int  NUM_SIZES   = 12;
    private static final int  FIRST_SIZE  = 1000;
    private static final int  SIZE_STEP   = 1000;
    private static final long DATA_SEED   = 20260609L;
    private static final int  WARMUP_REPS = 50;
    private static final int  WARMUP_SIZE = 500;

    // ----- output files -----
    private static final String FILE_INSERTION = "insertion_sort_data.txt";
    private static final String FILE_MERGE     = "merge_sort_data.txt";

    public static void main(String[] args) throws IOException, UnsortedException {
        System.out.println("=== Sorting Algorithm Benchmark ===");
        System.out.println("Author:        Eyob Gebreselassie");
        System.out.println("Algorithms:    Insertion Sort and Merge Sort");
        System.out.println("Sizes:         " + FIRST_SIZE + " to "
                                            + (FIRST_SIZE + (NUM_SIZES - 1) * SIZE_STEP)
                                            + " (step " + SIZE_STEP + ")");
        System.out.println("Runs per size: " + NUM_RUNS);
        System.out.println("Random seed:   " + DATA_SEED);
        System.out.println();

        // JVM warm-up so the HotSpot JIT has compiled the sort methods
        // before any timing measurements are taken.
        System.out.print("Warming up JVM ... ");
        long warmStart = System.nanoTime();
        warmUp();
        long warmMs = (System.nanoTime() - warmStart) / 1_000_000L;
        System.out.println("done in " + warmMs + " ms.");
        System.out.println();

        AbstractSort insertion = new InsertionSort();
        AbstractSort merge     = new MergeSort();

        try (PrintWriter wIns = new PrintWriter(new FileWriter(FILE_INSERTION));
             PrintWriter wMrg = new PrintWriter(new FileWriter(FILE_MERGE))) {

            Random rng = new Random(DATA_SEED);

            for (int s = 0; s < NUM_SIZES; s++) {
                int n = FIRST_SIZE + s * SIZE_STEP;

                StringBuilder lineIns = new StringBuilder().append(n);
                StringBuilder lineMrg = new StringBuilder().append(n);

                long sizeStart = System.nanoTime();

                for (int r = 0; r < NUM_RUNS; r++) {
                    // Generate one random array and use a copy of it for
                    // each algorithm so both sort the *same* data.
                    int[] data = randomArray(rng, n);
                    int[] copy = data.clone();

                    insertion.sort(data);
                    if (!isSorted(data)) {
                        throw new UnsortedException(
                            "InsertionSort produced an unsorted array at n=" + n
                            + ", run=" + r);
                    }
                    lineIns.append(' ').append(insertion.getCount())
                           .append(' ').append(insertion.getTime());

                    merge.sort(copy);
                    if (!isSorted(copy)) {
                        throw new UnsortedException(
                            "MergeSort produced an unsorted array at n=" + n
                            + ", run=" + r);
                    }
                    lineMrg.append(' ').append(merge.getCount())
                           .append(' ').append(merge.getTime());
                }

                wIns.println(lineIns.toString());
                wMrg.println(lineMrg.toString());
                wIns.flush();
                wMrg.flush();

                long sizeMs = (System.nanoTime() - sizeStart) / 1_000_000L;
                System.out.printf("size %5d : %2d runs done in %5d ms%n",
                                  n, NUM_RUNS, sizeMs);
            }
        }

        System.out.println();
        System.out.println("Wrote " + FILE_INSERTION);
        System.out.println("Wrote " + FILE_MERGE);
        System.out.println("Benchmark complete.");
    }

    /**
     * Runs each sort a number of times on a small input to give the
     * HotSpot JIT a chance to compile the hot methods before any
     * timing measurements begin.  Without this step the very first
     * timed sort runs are typically several times slower than later
     * runs and skew the average and the coefficient of variance.
     */
    private static void warmUp() {
        Random rng = new Random(1L);
        AbstractSort iSort = new InsertionSort();
        AbstractSort mSort = new MergeSort();
        for (int i = 0; i < WARMUP_REPS; i++) {
            int[] a = randomArray(rng, WARMUP_SIZE);
            iSort.sort(a.clone());
            mSort.sort(a.clone());
        }
    }

    /** Generates an array of n pseudo-random ints in the full int range. */
    private static int[] randomArray(Random rng, int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = rng.nextInt();
        }
        return a;
    }

    /** @return true iff the array is in non-decreasing order. */
    private static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i] < a[i - 1]) {
                return false;
            }
        }
        return true;
    }
}
