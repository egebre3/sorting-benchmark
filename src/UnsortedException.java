/**
 * File:    UnsortedException.java
 * Date:    June 9, 2026
 * Author:  Eyob Gebreselassie
 * Purpose: Checked exception that is thrown by the benchmarking program
 *          when a sorting algorithm produces an array that is not in
 *          non-decreasing order.  This enforces algorithmic correctness
 *          as part of the benchmark instead of silently recording
 *          timings that were computed from incorrect sort runs.
 */
public class UnsortedException extends Exception {

    /** Serial version UID for serialization (silences compiler warning). */
    private static final long serialVersionUID = 1L;

    public UnsortedException(String message) {
        super(message);
    }
}
