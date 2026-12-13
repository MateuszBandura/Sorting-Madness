package pl.put.poznan.transformer.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortStepLimitTest {
    private final AlgorithmRegistry<Integer> registry = AlgorithmRegistry.standard();

    @Test
    void stopsAfterOneCompleteStep() {
        checkStep("bubble-sort", List.of(1, 3, 2, 4));
        checkStep("selection-sort", List.of(1, 4, 3, 2));
        checkStep("insertion-sort", List.of(1, 4, 3, 2));
        checkStep("merge-sort", List.of(1, 4, 3, 2));
        checkStep("quick-sort", List.of(1, 3, 2, 4));
        checkStep("heap-sort", List.of(4, 2, 3, 1));
    }

    private void checkStep(String name, List<Integer> expected) {
        List<Integer> data = new ArrayList<>(List.of(4, 1, 3, 2));
        registry.get(name).sort(data, Comparator.naturalOrder(), 1);
        assertEquals(expected, data, name);
    }

    @Test
    void everyLimitPreservesDuplicatesAndCountsOnlyExecutedSteps() {
        List<Integer> input = List.of(3, 1, 4, 3, 5, 2, 0);
        List<Integer> expected = List.of(5, 4, 3, 3, 2, 1, 0);
        for (String name : registry.getNames()) {
            SortAlgorithm<Integer> algorithm = registry.get(name);
            SortStepCounter full = new SortStepCounter(0);
            List<Integer> complete = new ArrayList<>(input);
            algorithm.sort(complete, Comparator.reverseOrder(), full);
            assertEquals(expected, complete, name);
            for (int limit = -1; limit <= full.getSteps() + 1; limit++) {
                SortStepCounter counter = new SortStepCounter(limit);
                List<Integer> data = new ArrayList<>(input);
                algorithm.sort(data, Comparator.reverseOrder(), counter);
                if (limit <= 0 || limit >= full.getSteps()) {
                    assertEquals(full.getSteps(), counter.getSteps(), name);
                } else {
                    assertEquals(limit, counter.getSteps(), name);
                    data.sort(Comparator.reverseOrder());
                }
                assertEquals(expected, data, name);
            }
        }
    }
}
