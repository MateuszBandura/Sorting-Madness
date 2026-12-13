package pl.put.poznan.transformer.logic;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class BubbleSort<T> implements SortAlgorithm<T> {
    public static final String NAME = "bubble-sort";

    @Override
    public void sort(List<T> data, Comparator<? super T> comparator, SortStepCounter steps) {
        for (int end = data.size() - 1; end > 0 && steps.tryStep(); end--) {
            boolean swapped = false;
            for (int index = 0; index < end; index++) {
                if (comparator.compare(data.get(index), data.get(index + 1)) > 0) {
                    Collections.swap(data, index, index + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }
}
