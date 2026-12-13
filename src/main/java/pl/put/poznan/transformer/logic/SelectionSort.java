package pl.put.poznan.transformer.logic;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Selection sort: in every pass finds the smallest remaining element and moves it to the end
 * of the already sorted prefix.
 * <p>
 * Always makes O(n²) comparisons but at most n - 1 swaps. Not stable: equal elements may change
 * their relative order.
 *
 * @param <T> type of the elements to sort
 */
public final class SelectionSort<T> implements SortAlgorithm<T> {
    /** Name under which the algorithm is registered and selected in requests. */
    public static final String NAME = "selection-sort";

    /**
     * Sorts the list in place.
     *
     * @param data       list to sort; must support {@link List#set}
     * @param comparator order of the elements
     * @param steps      step counter for this run
     */
    @Override
    public void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps) {
        for (int start = 0; start < data.size() - 1 && steps.tryStep(); start++) {
            int smallest = start;
            for (int index = start + 1; index < data.size(); index++) {
                if (comparator.compare(data.get(index), data.get(smallest)) < 0) {
                    smallest = index;
                }
            }
            if (smallest != start) {
                Collections.swap(data, start, smallest);
            }
        }
    }
}
