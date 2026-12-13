package pl.put.poznan.transformer.logic;

import java.util.Comparator;
import java.util.List;

/**
 * Common contract for sorting lists of any element type.
 */
@FunctionalInterface
public interface SortAlgorithm<T> {

    /**
     * Sorts the list in place using the given comparator. The list must support
     * replacing its elements.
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
