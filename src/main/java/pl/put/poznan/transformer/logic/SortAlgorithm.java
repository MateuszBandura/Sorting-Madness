package pl.put.poznan.transformer.logic;

import java.util.Comparator;
import java.util.List;

/**
 * Common contract for sorting lists of any element type.
 * <p>
 * This is the strategy interface of the Strategy pattern: every sorting algorithm implements it,
 * so {@link SortService} can run any of them interchangeably and measure their execution time.
 *
 * @param <T> type of the elements to sort
 */
@FunctionalInterface
public interface SortAlgorithm<T> {

    /**
     * Sorts the list in place using the given comparator. The list must support
     * replacing its elements.
     *
     * @param data       list to sort; its elements are rearranged in place
     * @param comparator order of the elements; the algorithm sorts ascending according to it
     */
    default void sort(List<T> data, Comparator<? super T> comparator) {
        sort(data, comparator, 0);
    }

    /** A non-positive limit runs the algorithm to completion. */
    default void sort(List<T> data, Comparator<? super T> comparator, int stepLimit) {
        sort(data, comparator, new SortStepCounter(stepLimit));
    }

    /** Stops at a complete step boundary, preserving every input element. */
    void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps);
}
