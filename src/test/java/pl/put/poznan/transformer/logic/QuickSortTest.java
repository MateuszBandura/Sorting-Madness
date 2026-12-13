package pl.put.poznan.transformer.logic;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class QuickSortTest extends SortAlgorithmContractTest {
    @Override
    protected <T> SortAlgorithm<T> algorithm() {
        return new QuickSort<>();
    }

    @Test
    void sortsLargeListOfIdenticalElements() {
        List<Integer> input = Collections.nCopies(30_000, 7);
        List<Integer> data = new ArrayList<>(input);

        this.<Integer>algorithm().sort(data, Comparator.naturalOrder());

        assertEquals(input, data);
    }
}
