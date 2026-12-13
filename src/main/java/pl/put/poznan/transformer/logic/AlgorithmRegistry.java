package pl.put.poznan.transformer.logic;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Maps the names used in sorting requests to {@link SortAlgorithm} instances.
 * A new registry is empty. Use {@link #standard()} to start with the built-in algorithms.
 *
 * @param <T> type of elements handled by the registered algorithms
 */
public final class AlgorithmRegistry<T> {
    /** Sorting strategies indexed by their unique, case-sensitive names. */
    private final Map<String, SortAlgorithm<T>> algorithms = new LinkedHashMap<>();

    /** Creates an empty registry for registering a custom set of sorting algorithms. */
    public AlgorithmRegistry() {
    }

    /**
     * Creates a registry containing all six built-in sorting algorithms.
     *
     * @param <T> type of elements to sort
     * @return a new registry that can be extended with additional algorithms
     */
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

    /**
     * Registers an algorithm under a unique name without replacing existing entries.
     *
     * @param name exact name to use in sorting requests
     * @param algorithm sorting strategy to associate with the name
     * @throws IllegalArgumentException if the name is null, blank or already registered
     * @throws NullPointerException if the algorithm is null
     */
    public void register(String name, SortAlgorithm<T> algorithm) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Algorithm name must not be blank");
        }
        if (algorithms.putIfAbsent(name, Objects.requireNonNull(algorithm)) != null) {
            throw new IllegalArgumentException("Algorithm already registered: " + name);
        }
    }

    /**
     * Looks up a sorting strategy by its exact registered name.
     *
     * @param name algorithm name from a sorting request
     * @return the registered algorithm instance
     * @throws IllegalArgumentException if no algorithm is registered under the given name
     */
    public SortAlgorithm<T> get(String name) {
        SortAlgorithm<T> algorithm = algorithms.get(name);
        if (algorithm == null) {
            throw new IllegalArgumentException("Unknown sorting algorithm: " + name);
        }
        return algorithm;
    }

    /**
     * Lists the algorithm names available for sorting requests.
     *
     * @return an unmodifiable snapshot of the registered names in unspecified order
     */
    public Set<String> getNames() {
        return Set.copyOf(algorithms.keySet());
    }
}
