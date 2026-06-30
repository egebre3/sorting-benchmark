/**
 * File:    MergeSort.java
 * Date:    June 9, 2026
 * Author:  Eyob Gebreselassie
 * Purpose: Instrumented top-down merge sort.  Adapted from the canonical
 *          recursive presentation in Cormen, Leiserson, Rivest, and
 *          Stein, Introduction to Algorithms (3rd ed., MIT Press, 2009),
 *          pp. 30-37.
 *
 *          Critical operation counted: comparisons of the two front
 *          elements of the left and right halves during the merge step
 *          (the aux[j] less than aux[i] test).  This is the operation
 *          that determines merge sort's Theta(n log n) running time
 *          because exactly that many comparisons are performed when
 *          both halves still have elements remaining.
 *
 *          A single auxiliary buffer is allocated once per call to
 *          sort() and reused throughout the recursion, which avoids
 *          the additional garbage-collection cost of allocating a new
 *          temporary array at every merge step.
 */
public class MergeSort extends AbstractSort {

    @Override
    public void sort(int[] array) {
        startSort();

        if (array.length > 1) {
            int[] aux = new int[array.length];
            mergeSort(array, aux, 0, array.length - 1);
        }

        endSort();
    }

    /** Recursive divide step of merge sort. */
    private void mergeSort(int[] a, int[] aux, int lo, int hi) {
        if (lo >= hi) {
            return;
        }
        int mid = (lo + hi) >>> 1;          // unsigned shift avoids overflow
        mergeSort(a, aux, lo, mid);
        mergeSort(a, aux, mid + 1, hi);
        merge(a, aux, lo, mid, hi);
    }

    /**
     * Merge the two sorted sub-arrays a[lo..mid] and a[mid+1..hi] back
     * into a[lo..hi] using aux as scratch space.  Each time both sides
     * still have elements we perform exactly one critical-operation
     * comparison; iterations that simply drain the remaining side do
     * not count because no comparison is performed.
     */
    private void merge(int[] a, int[] aux, int lo, int mid, int hi) {
        // Copy a[lo..hi] into aux[lo..hi].
        for (int k = lo; k <= hi; k++) {
            aux[k] = a[k];
        }

        int i = lo;       // index into the left half
        int j = mid + 1;  // index into the right half

        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                a[k] = aux[j++];
            } else if (j > hi) {
                a[k] = aux[i++];
            } else {
                incrementCount();
                if (aux[j] < aux[i]) {
                    a[k] = aux[j++];
                } else {
                    a[k] = aux[i++];
                }
            }
        }
    }
}
