/**
 * File:    InsertionSort.java
 * Date:    June 9, 2026
 * Author:  Eyob Gebreselassie
 * Purpose: Instrumented straight insertion sort.  Adapted from the
 *          canonical version in Cormen, Leiserson, Rivest, and Stein,
 *          Introduction to Algorithms (3rd ed., MIT Press, 2009), p. 18.
 *
 *          Critical operation counted: comparisons of the key being
 *          inserted against an element already in the sorted prefix
 *          (the array[j] greater than key test inside the inner loop).
 *          This is the operation traditionally used in the textbook
 *          analysis of insertion sort because the total number of
 *          comparisons is what gives it its Theta(n*n) worst-case and
 *          average-case running times.
 *
 *          The "+= 1" increment of the count is encapsulated by the
 *          incrementCount() method from AbstractSort.
 */
public class InsertionSort extends AbstractSort {

    @Override
    public void sort(int[] array) {
        startSort();

        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;

            // Inner loop: shift larger elements right to make room for key.
            // Every iteration of the loop represents one critical-operation
            // comparison of array[j] with key, including the iteration in
            // which the comparison turns out to be false.
            while (j >= 0) {
                incrementCount();
                if (array[j] > key) {
                    array[j + 1] = array[j];
                    j--;
                } else {
                    break;
                }
            }
            array[j + 1] = key;
        }

        endSort();
    }
}
