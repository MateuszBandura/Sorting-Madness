package pl.put.poznan.transformer.logic;

import java.util.List;
import java.util.Objects;

public final class SortRequest<T> {
    private final String algorithm;
    private final List<T> data;
    private final SortOrder order;

    public SortRequest(String algorithm, List<T> data, SortOrder order) {
        this.algorithm = Objects.requireNonNull(algorithm);
        this.data = List.copyOf(data);
        this.order = Objects.requireNonNull(order);
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public List<T> getData() {
        return data;
    }

    public SortOrder getOrder() {
        return order;
    }
}
