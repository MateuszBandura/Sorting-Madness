package pl.put.poznan.transformer.logic;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class QuickSort<T> implements SortAlgorithm<T> {
    public static final String NAME = "quick-sort";

    @Override
    public void sort(List<T> data, Comparator<? super T> comparator) {
        Objects.requireNonNull(data, "data");
        Objects.requireNonNull(comparator, "comparator");
        if (data.size() < 2) {
            return;
        }
        quickSort(data, 0, data.size() - 1, comparator);
    }

    private void quickSort(List<T> data, int low, int high, Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int pivotIndex = partition(data, low, high, comparator);
        quickSort(data, low, pivotIndex - 1, comparator);
        quickSort(data, pivotIndex + 1, high, comparator);
    }

    private int partition(List<T> data, int low, int high, Comparator<? super T> comparator) {
        int mid = low + (high - low) / 2;
        Collections.swap(data, mid, high);
        T pivot = data.get(high);
        int i = low;
        for (int j = low; j < high; j++) {
            if (comparator.compare(data.get(j), pivot) <= 0) {
                Collections.swap(data, i, j);
                i++;
            }
        }
        Collections.swap(data, i, high);
        return i;
    }
}
