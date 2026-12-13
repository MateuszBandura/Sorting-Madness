package pl.put.poznan.transformer.logic;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable description of one sorting job: which algorithms to run, on which data and in which order.
 * <p>
 * The request validates itself when it is created, so every front-end (REST, console) rejects
 * the same invalid input with the same message.
 *
 * @param <T> type of the elements to sort
 */
public final class SortRequest<T> {
    /** Names of the algorithms to run, in the order in which their results are returned. */
    private final List<String> algorithms;
    /** Elements to sort; every algorithm works on its own copy of this list. */
    private final List<T> data;
    /** Requested sort direction, applied to every algorithm. */
    private final SortOrder order;
    private final int stepLimit;

    public SortRequest(List<String> algorithms, List<T> data, SortOrder order) {
        this(algorithms, data, order, 0);
    }

    /**
     * Creates a validated request.
     *
     * @param algorithms names of the algorithms to run: at least one, none blank, none repeated
     * @param data       elements to sort; must not be empty
     * @param order      sort direction
     * @param stepLimit  maximum steps per algorithm, unlimited if non-positive
     * @throws IllegalArgumentException if no algorithm is selected, a name is blank or repeated,
     *                                  or the data is empty or contains {@code null}
     * @throws NullPointerException     if an argument or an algorithm name is {@code null}
     */
    public SortRequest(List<String> algorithms, List<T> data, SortOrder order, int stepLimit) {
        this.stepLimit = stepLimit;
        this.algorithms = List.copyOf(algorithms);
        if (data.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Data must not contain null elements");
        }
        this.data = List.copyOf(data);
        this.order = Objects.requireNonNull(order, "order");

        if (this.algorithms.isEmpty()) {
            throw new IllegalArgumentException("At least one sorting algorithm must be selected");
        }
        Set<String> seen = new HashSet<>();
        for (String name : this.algorithms) {
            if (name.isBlank()) {
                throw new IllegalArgumentException("Algorithm name must not be blank");
            }
            if (!seen.add(name)) {
                throw new IllegalArgumentException("Algorithm selected more than once: " + name);
            }
        }
        if (this.data.isEmpty()) {
            throw new IllegalArgumentException("Data to sort must not be empty");
        }
    }

    public List<String> getAlgorithms() {
        return algorithms;
    }

    public List<T> getData() {
        return data;
    }

    public int getStepLimit() {
        return stepLimit;
    }

    public SortOrder getOrder() {
        return order;
    }
}
