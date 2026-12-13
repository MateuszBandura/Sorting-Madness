package pl.put.poznan.transformer.logic;

import java.util.List;
import java.util.Objects;

/**
 * Outcome of running one sorting algorithm: the possibly partially sorted data together with the algorithm name,
 * the sort direction and the measured execution time.
 *
 * @param <T> type of the elements after the last step
 */
public final class SortResult<T> {
    /** Name of the algorithm that produced this result, as registered in {@link AlgorithmRegistry}. */
    private final String algorithm;
    /** Elements after sorting or reaching the step limit. */
    private final List<T> data;
    /** Sort direction that was applied. */
    private final SortOrder order;
    /** Time the algorithm spent sorting, in milliseconds with a fractional part. */
    private final double timeMillis;

    /**
     * Creates a result.
     *
     * @param algorithm  name of the algorithm that sorted the data
     * @param data       elements after the last step; copied, so later changes to the list do not affect the result
     * @param order      sort direction that was applied
     * @param timeMillis execution time of the algorithm in milliseconds
     */
    public SortResult(String algorithm, List<T> data, SortOrder order, double timeMillis) {
        this.algorithm = Objects.requireNonNull(algorithm, "algorithm");
        this.data = List.copyOf(data);
        this.order = Objects.requireNonNull(order, "order");
        this.timeMillis = timeMillis;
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

    public double getTimeMillis() {
        return timeMillis;
    }
}
