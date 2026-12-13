package pl.put.poznan.transformer.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Merge sort: splits the list into halves, sorts each half recursively and merges the two sorted
 * halves.
 * <p>
 * O(n log n) in every case at the cost of an auxiliary buffer of size n. Stable: equal elements
 * keep their relative order.
 *
 * @param <T> type of the elements to sort
 */
public final class MergeSort<T> implements SortAlgorithm<T> {
    /** Name under which the algorithm is registered and selected in requests. */
    public static final String NAME = "merge-sort";

    /**
     * Sorts the list in place.
     *
     * @param data       list to sort; must support {@link List#set}
     * @param comparator order of the elements
     * @param steps      step counter for this run
     */
    @Override
    public void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps) {
        if (data.size() < 2) {
            return;
        }
        List<T> buffer = new ArrayList<>(data);
        sortRange(data, buffer, 0, data.size(), comparator, steps);
    }

    /**
     * Sorts the range {@code [from, to)} of {@code data}.
     *
     * @param data       list being sorted
     * @param buffer     auxiliary list of the same size, used while merging
     * @param from       first index of the range, inclusive
     * @param to         end of the range, exclusive
     * @param comparator order of the elements
     * @param steps      shared counter for all merges
     */
    private void sortRange(List<T> data, List<T> buffer, int from, int to,
                           Comparator<? super T> comparator, SortStepCounter steps) {
        if (to - from < 2 || !steps.hasNext()) {
            return;
        }
        int middle = (from + to) >>> 1;
        sortRange(data, buffer, from, middle, comparator, steps);
        sortRange(data, buffer, middle, to, comparator, steps);
        if (steps.tryStep()) {
            merge(data, buffer, from, middle, to, comparator);
        }
    }

    /**
     * Merges the sorted ranges {@code [from, middle)} and {@code [middle, to)} of {@code data}.
     * On equal elements the left one goes first, which keeps the sort stable.
     *
     * @param data       list being sorted
     * @param buffer     auxiliary list of the same size
     * @param from       start of the left range, inclusive
     * @param middle     end of the left range and start of the right range
     * @param to         end of the right range, exclusive
     * @param comparator order of the elements
     */
    private void merge(List<T> data, List<T> buffer, int from, int middle, int to,
                       Comparator<? super T> comparator) {
        for (int index = from; index < to; index++) {
            buffer.set(index, data.get(index));
        }
        int left = from;
        int right = middle;
        for (int index = from; index < to; index++) {
            boolean takeLeft = right >= to
                    || (left < middle && comparator.compare(buffer.get(left), buffer.get(right)) <= 0);
            data.set(index, takeLeft ? buffer.get(left++) : buffer.get(right++));
        }
    }
}
