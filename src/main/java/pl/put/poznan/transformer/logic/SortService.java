package pl.put.poznan.transformer.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SortService<T> {
    private final AlgorithmRegistry<T> registry;

    public SortService(AlgorithmRegistry<T> registry) {
        this.registry = registry;
    }

    public SortResult<T> sort(SortRequest<T> request, Comparator<? super T> comparator) {
        SortAlgorithm<T> algorithm = registry.get(request.getAlgorithm());
        List<T> data = new ArrayList<>(request.getData());
        algorithm.sort(data, request.getOrder().applyTo(comparator));
        return new SortResult<>(data, request);
    }
}
