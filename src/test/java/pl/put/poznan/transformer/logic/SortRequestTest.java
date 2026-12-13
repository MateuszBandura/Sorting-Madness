package pl.put.poznan.transformer.logic;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortRequestTest {

    @Test
    void rejectsNullDataElements() {
        assertThrows(IllegalArgumentException.class,
                () -> new SortRequest<>(List.of("bubble-sort"), Arrays.asList(1, null), SortOrder.ASCENDING));
    }

    @Test
    void rejectsEmptyData() {
        assertThrows(IllegalArgumentException.class,
                () -> new SortRequest<>(List.of("bubble-sort"), List.of(), SortOrder.ASCENDING));
    }

    @Test
    void rejectsRequestWithoutAlgorithms() {
        assertThrows(IllegalArgumentException.class,
                () -> new SortRequest<>(List.of(), List.of(1), SortOrder.ASCENDING));
    }

    @Test
    void rejectsAlgorithmSelectedTwice() {
        assertThrows(IllegalArgumentException.class,
                () -> new SortRequest<>(List.of("bubble-sort", "bubble-sort"), List.of(1), SortOrder.ASCENDING));
    }

    @Test
    void rejectsBlankAlgorithmName() {
        assertThrows(IllegalArgumentException.class,
                () -> new SortRequest<>(List.of(" "), List.of(1), SortOrder.ASCENDING));
    }

    @Test
    void keepsItsOwnCopyOfTheData() {
        List<Integer> data = new ArrayList<>(List.of(2, 1));
        SortRequest<Integer> request = new SortRequest<>(List.of("bubble-sort"), data, SortOrder.ASCENDING);

        data.clear();

        assertEquals(List.of(2, 1), request.getData());
    }
}
