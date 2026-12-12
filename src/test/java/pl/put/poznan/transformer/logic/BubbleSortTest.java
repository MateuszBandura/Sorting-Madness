package pl.put.poznan.transformer.logic;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BubbleSortTest {
    @Test
    void sortsNumbersAndPreservesDuplicates() {
        List<Integer> data = new ArrayList<>(List.of(10, -2, 1, -2));
        new BubbleSort<Integer>().sort(data, Comparator.naturalOrder());
        assertEquals(List.of(-2, -2, 1, 10), data);
    }

    @Test
    void usesCustomTextComparatorAndPreservesOrderOfEqualElements() {
        List<String> data = new ArrayList<>(List.of("xx", "z", "aa", "z"));
        Comparator<CharSequence> byLength = Comparator.comparingInt(CharSequence::length);
        new BubbleSort<String>().sort(data, byLength);
        assertEquals(List.of("z", "z", "xx", "aa"), data);
    }

    @Test
    void handlesEmptyAndSingletonLists() {
        BubbleSort<Integer> algorithm = new BubbleSort<>();
        algorithm.sort(List.of(), Comparator.naturalOrder());
        algorithm.sort(List.of(1), Comparator.naturalOrder());
    }

    @Test
    void preservesAnAlreadySortedList() {
        List<Integer> data = new ArrayList<>(List.of(1, 2, 3));
        new BubbleSort<Integer>().sort(data, Comparator.naturalOrder());
        assertEquals(List.of(1, 2, 3), data);
    }
}
