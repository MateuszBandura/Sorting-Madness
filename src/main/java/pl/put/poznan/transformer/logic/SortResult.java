package pl.put.poznan.transformer.logic;

import java.util.List;

public final class SortResult<T> {
    private final List<T> data;
    private final String algorithm;
    private final SortOrder order;

    public SortResult(List<T> data, SortRequest<T> request) {
        this.data = List.copyOf(data);
        this.algorithm = request.getAlgorithm();
        this.order = request.getOrder();
    }

    public List<T> getData() {
        return data;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public SortOrder getOrder() {
        return order;
    }
}
