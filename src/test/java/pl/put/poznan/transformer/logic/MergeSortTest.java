package pl.put.poznan.transformer.logic;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MergeSortTest extends SortAlgorithmContractTest {
    @Override
    protected <T> SortAlgorithm<T> algorithm() {
        return new MergeSort<>();
    }

    @Test
    void keepsRelativeOrderOfEqualElements() {
        List<String> data = new ArrayList<>(List.of("bb", "a", "cc", "d", "aa"));
        new MergeSort<String>().sort(data, Comparator.comparingInt(String::length));
        assertEquals(List.of("a", "d", "bb", "cc", "aa"), data);
    }
}
