package pl.put.poznan.transformer.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Tests every sorting algorithm must pass. Each algorithm gets a subclass that only says which
 * algorithm to create.
 */
abstract class SortAlgorithmContractTest {

    /** Creates a fresh instance of the algorithm under test. */
    protected abstract <T> SortAlgorithm<T> algorithm();

    private <T> List<T> sorted(List<T> input, Comparator<? super T> comparator) {
        List<T> data = new ArrayList<>(input);
        this.<T>algorithm().sort(data, comparator);
        return data;
    }

    @Test
    void sortsNumbersWithDuplicatesAndNegatives() {
        assertEquals(List.of(-7, -2, -2, 0, 3, 10, 10),
                sorted(List.of(10, -2, 3, 10, 0, -7, -2), Comparator.naturalOrder()));
    }

    @Test
    void sortsTextLexicographically() {
        assertEquals(List.of("Zebra", "ala", "kot", "kot", "ma"),
                sorted(List.of("kot", "ma", "ala", "Zebra", "kot"), Comparator.naturalOrder()));
    }

    @Test
    void sortsInDescendingOrderWithReversedComparator() {
        assertEquals(List.of(5, 3, 3, 1),
                sorted(List.of(3, 1, 5, 3), Comparator.<Integer>naturalOrder().reversed()));
    }

    @Test
    void leavesEmptyListEmpty() {
        assertEquals(List.of(), sorted(List.<Integer>of(), Comparator.naturalOrder()));
    }

    @Test
    void leavesSingleElementUnchanged() {
        assertEquals(List.of(42), sorted(List.of(42), Comparator.naturalOrder()));
    }

    @Test
    void keepsAlreadySortedListSorted() {
        assertEquals(List.of(1, 2, 3, 4), sorted(List.of(1, 2, 3, 4), Comparator.naturalOrder()));
    }

    @Test
    void sortsReverseSortedList() {
        assertEquals(List.of(1, 2, 3, 4, 5), sorted(List.of(5, 4, 3, 2, 1), Comparator.naturalOrder()));
    }

    @Test
    void matchesJavaSortOnRandomData() {
        Random random = new Random(42);
        List<Integer> input = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            input.add(random.nextInt(101) - 50);
        }
        List<Integer> expected = new ArrayList<>(input);
        expected.sort(Comparator.naturalOrder());

        assertEquals(expected, sorted(input, Comparator.naturalOrder()));
    }

    @Test
    void sortsTextInDescendingOrder() {
        assertEquals( List.of("ma", "kot", "kot", "ala", "Zebra"),
            sorted( List.of("kot", "ma", "ala", "Zebra", "kot"),
                Comparator.<String>naturalOrder().reversed()));
    }
}
