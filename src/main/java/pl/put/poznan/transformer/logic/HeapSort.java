package pl.put.poznan.transformer.logic;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class HeapSort<T> implements SortAlgorithm<T> {
    public static final String NAME = "heap-sort";

    @Override
    public void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps) {
        Objects.requireNonNull(data, "data");
        Objects.requireNonNull(comparator, "comparator");
        int n = data.size();
        if (n < 2) {
            return;
        }

        for (int i = n / 2 - 1; i >= 0 && steps.tryStep(); i--) {
            heapify(data, n, i, comparator);
        }

        for (int end = n - 1; end > 0 && steps.tryStep(); end--) {
            Collections.swap(data, 0, end);
            heapify(data, end, 0, comparator);
        }
    }

    private void heapify(List<T> data, int heapSize, int root, Comparator<? super T> comparator) {
        while (true) {
            int largest = root;
            int left = 2 * root + 1;
            int right = 2 * root + 2;

            if (left < heapSize && comparator.compare(data.get(left), data.get(largest)) > 0) {
                largest = left;
            }
            if (right < heapSize && comparator.compare(data.get(right), data.get(largest)) > 0) {
                largest = right;
            }
            if (largest == root) {
                break;
            }
            Collections.swap(data, root, largest);
            root = largest;
        }
    }
}
