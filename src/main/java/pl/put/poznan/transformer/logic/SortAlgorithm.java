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
    void sort(List<T> data, Comparator<? super T> comparator);
}
