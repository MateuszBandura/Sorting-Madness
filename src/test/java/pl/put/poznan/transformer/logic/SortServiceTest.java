package pl.put.poznan.transformer.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SortServiceTest {
    private static final Comparator<Integer> NATURAL = Comparator.naturalOrder();

    /** Algorithm that records the input it received, then sorts with Bubble Sort. */
    private static final class RecordingAlgorithm implements SortAlgorithm<Integer> {
        final List<List<Integer>> inputs = new ArrayList<>();

        @Override
        public void sort(List<Integer> data, Comparator<? super Integer> comparator, SortStepCounter steps) {
            inputs.add(List.copyOf(data));
            new BubbleSort<Integer>().sort(data, comparator, steps);
        }
    }

    private static SortService<Integer> serviceWithTicks(AlgorithmRegistry<Integer> registry, long... ticks) {
        return new SortService<>(registry, LongStream.of(ticks).iterator()::nextLong);
    }

    private static SortRequest<Integer> request(List<String> algorithms, SortOrder order) {
        return new SortRequest<>(algorithms, List.of(3, 1, 2), order);
    }

    @Test
    void measuresExecutionTimeOfEachAlgorithmInMilliseconds() {
        AlgorithmRegistry<Integer> registry = AlgorithmRegistry.standard();
        registry.register("other", new BubbleSort<>());

        List<SortResult<Integer>> results = serviceWithTicks(registry, 0, 2_500_000, 10_000_000, 10_250_000)
                .sort(request(List.of("bubble-sort", "other"), SortOrder.ASCENDING), NATURAL);

        assertEquals(2.5, results.get(0).getTimeMillis(), 1e-9);
        assertEquals(0.25, results.get(1).getTimeMillis(), 1e-9);
    }

    @Test
    void returnsOneSortedResultPerAlgorithmInRequestedOrder() {
        AlgorithmRegistry<Integer> registry = AlgorithmRegistry.standard();
        registry.register("other", new BubbleSort<>());

        List<SortResult<Integer>> results = new SortService<>(registry)
                .sort(request(List.of("other", "bubble-sort"), SortOrder.ASCENDING), NATURAL);

        assertEquals(2, results.size());
        assertEquals("other", results.get(0).getAlgorithm());
        assertEquals("bubble-sort", results.get(1).getAlgorithm());
        for (SortResult<Integer> result : results) {
            assertEquals(List.of(1, 2, 3), result.getData());
            assertEquals(SortOrder.ASCENDING, result.getOrder());
            assertTrue(result.getTimeMillis() >= 0);
        }
    }

    @Test
    void givesEveryAlgorithmItsOwnCopyOfTheOriginalData() {
        RecordingAlgorithm first = new RecordingAlgorithm();
        RecordingAlgorithm second = new RecordingAlgorithm();
        AlgorithmRegistry<Integer> registry = new AlgorithmRegistry<>();
        registry.register("first", first);
        registry.register("second", second);

        new SortService<>(registry).sort(request(List.of("first", "second"), SortOrder.ASCENDING), NATURAL);

        assertEquals(List.of(List.of(3, 1, 2)), first.inputs);
        assertEquals(List.of(List.of(3, 1, 2)), second.inputs);
    }

    @Test
    void sortsSupportedTypesWithEveryStandardAlgorithm() {
        assertNaturalOrder(List.of(10, -2, 1, 1), List.of(-2, 1, 1, 10));
        assertNaturalOrder(List.of(10.25, 2.5, -0.75), List.of(-0.75, 2.5, 10.25));
        assertNaturalOrder(List.of("2", "10", "ala"), List.of("10", "2", "ala"));
    }

    private static <T extends Comparable<? super T>> void assertNaturalOrder(List<T> input, List<T> expected) {
        AlgorithmRegistry<T> registry = AlgorithmRegistry.standard();
        SortRequest<T> request = new SortRequest<>(List.copyOf(registry.getNames()), input, SortOrder.ASCENDING);

        for (SortResult<T> result : new SortService<>(registry).sort(request, Comparator.naturalOrder())) {
            assertEquals(expected, result.getData(), result.getAlgorithm());
        }
    }

    @Test
    void sortsInDescendingOrderWithEveryStandardAlgorithm() {
        AlgorithmRegistry<Integer> registry = AlgorithmRegistry.standard();
        SortRequest<Integer> request = new SortRequest<>(
            List.copyOf(registry.getNames()), List.of(3, 1, 5, 3, -2), SortOrder.DESCENDING);
        List<SortResult<Integer>> results = new SortService<>(registry).sort(request, NATURAL);
        for (SortResult<Integer> result : results) {
            assertEquals( List.of(5, 3, 3, 1, -2), result.getData(), result.getAlgorithm());
            assertEquals(SortOrder.DESCENDING, result.getOrder());
        }
    }

    @Test
    void rejectsUnknownAlgorithmBeforeRunningAny() {
        RecordingAlgorithm known = new RecordingAlgorithm();
        AlgorithmRegistry<Integer> registry = new AlgorithmRegistry<>();
        registry.register("known", known);
        SortService<Integer> service = new SortService<>(registry);
        SortRequest<Integer> request = request(List.of("known", "missing"), SortOrder.ASCENDING);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.sort(request, NATURAL));

        assertTrue(error.getMessage().contains("missing"));
        assertTrue(known.inputs.isEmpty());
    }
}
