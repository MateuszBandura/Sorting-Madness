package pl.put.poznan.transformer.logic;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class QuickSort<T> implements SortAlgorithm<T> {
    public static final String NAME = "quick-sort";

    @Override
    public void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps) {
        Objects.requireNonNull(data, "data");
        Objects.requireNonNull(comparator, "comparator");
        if (data.size() < 2) {
            return;
        }
        quickSort(data, 0, data.size() - 1, comparator, steps);
    }

    private void quickSort(List<T> data, int low, int high,
                           Comparator<? super T> comparator, SortStepCounter steps) {
        while (low < high && steps.tryStep()) {
            T pivot = data.get(low + (high - low) / 2);
            int equalStart = low;
            int current = low;
            int equalEnd = high;

            while (current <= equalEnd) {
                int comparison = comparator.compare(data.get(current), pivot);
                if (comparison < 0) {
                    Collections.swap(data, equalStart, current);
                    equalStart++;
                    current++;
                } else if (comparison > 0) {
                    Collections.swap(data, current, equalEnd);
                    equalEnd--;
                } else {
                    current++;
                }
            }

            // Recurse on the smaller partition to keep stack usage logarithmic.
            if (equalStart - low < high - equalEnd) {
                quickSort(data, low, equalStart - 1, comparator, steps);
                low = equalEnd + 1;
            } else {
                quickSort(data, equalEnd + 1, high, comparator, steps);
                high = equalStart - 1;
            }
        }
    }
}
