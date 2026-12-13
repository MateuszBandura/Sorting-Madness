package pl.put.poznan.transformer.rest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SortControllerTest {
    private static final String[] ALGORITHMS = {
            "quick-sort", "heap-sort", "bubble-sort", "merge-sort", "insertion-sort", "selection-sort"
    };

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new SortController()).build();

    @Test
    void appliesLimitIndependentlyToEachAlgorithm() throws Exception {
        mvc.perform(post("/sort/numbers")
                        .param("algorithm", "bubble-sort,merge-sort")
                        .param("stepLimit", "1")
                        .contentType(MediaType.APPLICATION_JSON).content("[4,1,3,2]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].data", contains(1, 3, 2, 4)))
                .andExpect(jsonPath("$[1].data", contains(1, 4, 3, 2)));
    }

    @Test
    void limitsTextSorting() throws Exception {
        mvc.perform(post("/sort/text")
                        .param("algorithm", "insertion-sort")
                        .param("stepLimit", "1")
                        .contentType(MediaType.APPLICATION_JSON).content("[\"c\",\"b\",\"a\"]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].data", contains("b", "c", "a")));
    }

    @Test
    void listsSixAvailableAlgorithms() throws Exception {
        mvc.perform(get("/sort/algorithms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", containsInAnyOrder(ALGORITHMS)));
    }

    @Test
    void returnsSortedDataAndTimeForEverySelectedAlgorithm() throws Exception {
        mvc.perform(post("/sort/numbers")
                        .param("algorithm", String.join(",", ALGORITHMS))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[10,2.5,2.5,-1]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(ALGORITHMS.length)))
                .andExpect(jsonPath("$[*].algorithm", contains(ALGORITHMS)))
                .andExpect(result -> {
                    for (int index = 0; index < ALGORITHMS.length; index++) {
                        String path = "$[" + index + "]";
                        jsonPath(path + ".data", contains(-1, 2.5, 2.5, 10)).match(result);
                        jsonPath(path + ".timeMillis").value(greaterThanOrEqualTo(0.0), Double.class).match(result);
                    }
                });
    }

    @Test
    void sortsTextWithOneAlgorithm() throws Exception {
        mvc.perform(post("/sort/text")
                        .param("algorithm", "heap-sort")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"2\",\"10\",\"ala\"]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].data", contains("10", "2", "ala")));
    }

    @Test
    void rejectsEmptyData() throws Exception {
        mvc.perform(post("/sort/numbers")
                        .param("algorithm", "heap-sort")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Data to sort must not be empty"));
    }

    @Test
    void rejectsMissingOrEmptyAlgorithmSelection() throws Exception {
        mvc.perform(post("/sort/numbers").contentType(MediaType.APPLICATION_JSON).content("[1]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("At least one sorting algorithm must be selected"));

        mvc.perform(post("/sort/text").param("algorithm", "")
                        .contentType(MediaType.APPLICATION_JSON).content("[\"ala\"]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("At least one sorting algorithm must be selected"));
    }

    @Test
    void rejectsDuplicateOrUnknownAlgorithms() throws Exception {
        for (String selection : List.of("heap-sort,heap-sort", "heap-sort,unknown")) {
            mvc.perform(post("/sort/numbers").param("algorithm", selection)
                            .contentType(MediaType.APPLICATION_JSON).content("[1]"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").isString());
        }
    }
}
