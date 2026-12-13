package pl.put.poznan.transformer.logic;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class AlgorithmRegistry<T> {
    private final Map<String, SortAlgorithm<T>> algorithms = new LinkedHashMap<>();

    public static <T> AlgorithmRegistry<T> standard() {
        AlgorithmRegistry<T> registry = new AlgorithmRegistry<>();
        registry.register(BubbleSort.NAME, new BubbleSort<>());
        registry.register(SelectionSort.NAME, new SelectionSort<>());
        registry.register(InsertionSort.NAME, new InsertionSort<>());
        registry.register(MergeSort.NAME, new MergeSort<>());
        registry.register(QuickSort.NAME, new QuickSort<>());
        registry.register(HeapSort.NAME, new HeapSort<>());
        return registry;
    }

    public void register(String name, SortAlgorithm<T> algorithm) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Algorithm name must not be blank");
        }
        if (algorithms.putIfAbsent(name, Objects.requireNonNull(algorithm)) != null) {
            throw new IllegalArgumentException("Algorithm already registered: " + name);
        }
    }

    public SortAlgorithm<T> get(String name) {
        SortAlgorithm<T> algorithm = algorithms.get(name);
        if (algorithm == null) {
            throw new IllegalArgumentException("Unknown sorting algorithm: " + name);
        }
        return algorithm;
    }

    public Set<String> getNames() {
        return Set.copyOf(algorithms.keySet());
    }
}
