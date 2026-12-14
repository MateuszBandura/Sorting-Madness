package pl.put.poznan.transformer.logic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Runs sorting requests and measures how long each algorithm takes.
 * <p>
 * This is the context of the Strategy pattern: each {@link SortAlgorithm} is an interchangeable
 * strategy looked up by name in the {@link AlgorithmRegistry}, and this class runs the selected
 * strategies and collects their execution times in one place, so no algorithm has to measure itself.
 *
 * @param <T> type of the elements to sort
 */
public final class SortService<T extends Comparable<? super T>> {
    private static final Logger logger = LoggerFactory.getLogger(SortService.class);

    /** Divisor for converting elapsed nanoseconds to milliseconds. */
    private static final double NANOS_PER_MILLI = 1_000_000.0;

    /** Source of the available algorithms. */
    private final AlgorithmRegistry<T> registry;
    /** Source of time in nanoseconds; {@link System#nanoTime()} outside of tests. */
    private final LongSupplier nanoTime;

    /**
     * Creates a service that measures time with {@link System#nanoTime()}.
     *
     * @param registry algorithms that requests may select
     * @throws NullPointerException if the registry is null
     */
    public SortService(AlgorithmRegistry<T> registry) {
        this(registry, System::nanoTime);
    }

    /**
     * Creates a service with a custom time source, so tests can control the measured times.
     *
     * @param registry algorithms that requests may select
     * @param nanoTime monotonic time source in nanoseconds
     * @throws NullPointerException if the registry or time source is null
     */
    public SortService(AlgorithmRegistry<T> registry, LongSupplier nanoTime) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime");
    }

    /**
     * Sorts the request using the elements' natural order in the requested direction.
     *
     * @param request algorithms, input data, sort direction and per-algorithm step limit
     * @return an unmodifiable list of results in the requested algorithm order
     * @throws IllegalArgumentException if any selected algorithm is unknown
     */
    public List<SortResult<T>> sort(SortRequest<T> request) {
        return sort(request, Comparator.naturalOrder());
    }

    /**
     * Sorts the request's data with every selected algorithm. Each algorithm gets its own copy of
     * the original data and its own step counter. A result may be partially sorted when the
     * step limit is reached. The measured time excludes copying the data and creating the result.
     *
     * @param request    algorithms, input data, sort direction and per-algorithm step limit
     * @param comparator ascending order of the elements; reversed for {@link SortOrder#DESCENDING}
     * @return an unmodifiable list of results in the requested algorithm order
     * @throws IllegalArgumentException if any selected algorithm is unknown; in that case no algorithm runs
     */
    public List<SortResult<T>> sort(SortRequest<T> request, Comparator<? super T> comparator) {
        List<String> names = request.getAlgorithms();
        logger.info("Executing sort request: algorithms={}, dataSize={}, order={}, stepLimit={}",
                names, request.getData().size(), request.getOrder(), request.getStepLimit());

        List<SortAlgorithm<T>> algorithms = new ArrayList<>();
        for (String name : names) {
            algorithms.add(registry.get(name));
        }

        Comparator<? super T> ordered = request.getOrder().applyTo(comparator);
        List<SortResult<T>> results = new ArrayList<>();
        for (int index = 0; index < algorithms.size(); index++) {
            String algorithmName = names.get(index);
            List<T> data = new ArrayList<>(request.getData());
            SortStepCounter steps = new SortStepCounter(request.getStepLimit());
            long start = nanoTime.getAsLong();
            algorithms.get(index).sort(data, ordered, steps);
            double timeMillis = (nanoTime.getAsLong() - start) / NANOS_PER_MILLI;

            logger.debug("Finished sorting: algorithm={}, dataSize={}, timeMillis={}",
                    algorithmName, data.size(), timeMillis);
            results.add(new SortResult<>(algorithmName, data, request.getOrder(), timeMillis));
        }
        return List.copyOf(results);
    }
}
