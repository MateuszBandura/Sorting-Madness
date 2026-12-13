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
     * Sorts the list in place to completion using the given comparator. The list must support
     * replacing its elements.
     *
     * @param data       list to sort; its elements are rearranged in place
     * @param comparator order of the elements; the algorithm sorts ascending according to it
     */
    default void sort(List<T> data, Comparator<? super T> comparator) {
        sort(data, comparator, 0);
    }

    /**
     * Sorts the list in place for at most the specified number of algorithm steps.
     * Each call starts with a fresh step counter.
     *
     * @param data list whose elements can be rearranged in place
     * @param comparator ordering to apply to the elements
     * @param stepLimit maximum number of complete steps, or a non-positive value for no limit
     */
    default void sort(List<T> data, Comparator<? super T> comparator, int stepLimit) {
        sort(data, comparator, new SortStepCounter(stepLimit));
    }

    /**
     * Sorts the list in place until sorting finishes or the counter runs out of steps.
     * Implementations reserve each step with {@link SortStepCounter#tryStep()} and
     * finish it before stopping, so even a partial result retains every input element.
     *
     * @param data list whose elements can be rearranged in place
     * @param comparator ordering to apply to the elements
     * @param steps counter shared by all recursive calls during this sort
     */
    void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps);
}
