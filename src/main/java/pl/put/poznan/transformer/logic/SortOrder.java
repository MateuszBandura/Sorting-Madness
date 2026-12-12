package pl.put.poznan.transformer.logic;

import java.util.Comparator;

public enum SortOrder {
    ASCENDING,
    DESCENDING;

    public <T> Comparator<T> applyTo(Comparator<T> comparator) {
        return this == ASCENDING ? comparator : comparator.reversed();
    }
}
