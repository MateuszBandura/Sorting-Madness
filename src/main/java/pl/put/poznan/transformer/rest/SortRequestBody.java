package pl.put.poznan.transformer.rest;

import pl.put.poznan.transformer.logic.SortOrder;
import pl.put.poznan.transformer.logic.SortRequest;

import java.util.List;
import java.util.Objects;

/**
 * JSON body of a sorting request: the data to sort together with all sorting parameters.
 * <p>
 * Example: {@code {"data": [3, 1, 2], "algorithms": ["bubble-sort", "quick-sort"], "order": "DESCENDING",
 * "stepLimit": 1}}.
 * A missing {@code order} means ascending and a missing {@code stepLimit} means sorting to the end.
 * Missing {@code data} or {@code algorithms} are treated as empty, which {@link SortRequest} rejects,
 * so the client gets HTTP 400 with an explanation.
 *
 * @param <T> type of the elements to sort
 */
public class SortRequestBody<T> {
    /** Elements to sort. */
    private List<T> data;
    /** Names of the algorithms to run, as listed by {@code GET /sort/algorithms}. */
    private List<String> algorithms;
    /** Sort direction; ascending when omitted. */
    private SortOrder order;
    /** Maximum number of steps per algorithm; omitted, zero or negative means sorting to the end. */
    private Integer stepLimit;

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }

    public List<String> getAlgorithms() {
        return algorithms;
    }

    public void setAlgorithms(List<String> algorithms) {
        this.algorithms = algorithms;
    }

    public SortOrder getOrder() {
        return order;
    }

    public void setOrder(SortOrder order) {
        this.order = order;
    }

    public Integer getStepLimit() {
        return stepLimit;
    }

    public void setStepLimit(Integer stepLimit) {
        this.stepLimit = stepLimit;
    }

    /**
     * Converts the body into a validated request for the logic layer, filling in the defaults.
     *
     * @return request with the same data and parameters
     * @throws IllegalArgumentException if the data or the algorithm selection is invalid
     */
    SortRequest<T> toSortRequest() {
        List<String> selected = algorithms == null ? List.of() : algorithms;
        if (selected.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Algorithm name must not be blank");
        }
        return new SortRequest<>(
                selected,
                data == null ? List.of() : data,
                order == null ? SortOrder.ASCENDING : order,
                stepLimit == null ? 0 : stepLimit);
    }
}
