/**
 * File:    AbstractSort.java
 * Date:    June 9, 2026
 * Author:  Eyob Gebreselassie
 * Purpose: Abstract base class for all sorting algorithms in this benchmark
 *          study.  Provides the timing and critical-operation counting
 *          infrastructure that every concrete sort class shares.
 *
 *          Concrete subclasses must:
 *            - implement sort(int[] array)
 *            - call startSort() at the beginning of sort()
 *            - call incrementCount() each time the chosen critical
 *              operation is executed
 *            - call endSort() at the end of sort()
 */
public abstract class AbstractSort {

    /** Running count of the critical operation for the current sort. */
    private int count;

    /** System nanosecond time recorded when the current sort began. */
    private long startTime;

    /** Elapsed time in nanoseconds for the most recent sort. */
    private long elapsedTime;

    /**
     * Sorts the supplied array in non-decreasing order.  Concrete
     * implementations must call startSort() first and endSort() last,
     * and must call incrementCount() for every critical operation.
     */
    public abstract void sort(int[] array);

    /** Resets the counter and records the start time of a sort. */
    protected void startSort() {
        count = 0;
        startTime = System.nanoTime();
    }

    /** Computes the elapsed time of a sort in nanoseconds. */
    protected void endSort() {
        elapsedTime = System.nanoTime() - startTime;
    }

    /** Increments the critical-operation counter by one. */
    protected void incrementCount() {
        count++;
    }

    /** @return the final critical-operation count for the last sort. */
    public int getCount() {
        return count;
    }

    /** @return the elapsed time of the last sort, in nanoseconds. */
    public long getTime() {
        return elapsedTime;
    }
}
