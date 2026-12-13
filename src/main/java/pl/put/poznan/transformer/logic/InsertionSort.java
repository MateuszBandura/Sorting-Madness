package pl.put.poznan.transformer.logic;

import java.util.Comparator;
import java.util.List;

/**
 * Insertion sort: takes the elements one by one and inserts each into its place in the already
 * sorted prefix, shifting larger elements one position to the right.
 * <p>
 * O(n²) in general but close to O(n) for nearly sorted data. Stable: equal elements keep their
 * relative order.
 *
 * @param <T> type of the elements to sort
 */
public final class InsertionSort<T> implements SortAlgorithm<T> {
    /** Name under which the algorithm is registered and selected in requests. */
    public static final String NAME = "insertion-sort";

    /**
     * Sorts the list in place.
     *
     * @param data       list to sort; must support {@link List#set}
     * @param comparator order of the elements
     * @param steps      step counter for this run
     */
    @Override
    public void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps) {
        for (int next = 1; next < data.size() && steps.tryStep(); next++) {
            T element = data.get(next);
            int position = next;
            while (position > 0 && comparator.compare(data.get(position - 1), element) > 0) {
                data.set(position, data.get(position - 1));
                position--;
            }
            data.set(position, element);
        }
    }
}
