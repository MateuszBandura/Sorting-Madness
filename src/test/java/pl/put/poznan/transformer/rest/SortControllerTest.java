package pl.put.poznan.transformer.rest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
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

    private ResultActions postJson(String path, String body) throws Exception {
        return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String allAlgorithmsJson() {
        return "[\"" + String.join("\",\"", ALGORITHMS) + "\"]";
    }

    @Test
    void appliesLimitIndependentlyToEachAlgorithm() throws Exception {
        postJson("/sort/numbers",
                "{\"data\": [4, 1, 3, 2], \"algorithms\": [\"bubble-sort\", \"merge-sort\"], \"stepLimit\": 1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].data", contains(1, 3, 2, 4)))
                .andExpect(jsonPath("$[1].data", contains(1, 4, 3, 2)));
    }

    @Test
    void limitsTextSorting() throws Exception {
        postJson("/sort/text", "{\"data\": [\"c\", \"b\", \"a\"], \"algorithms\": [\"insertion-sort\"], \"stepLimit\": 1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].data", contains("b", "c", "a")));
    }

    @Test
    void sortsToTheEndWhenLimitIsMissingZeroOrNegative() throws Exception {
        for (String limit : List.of("", ", \"stepLimit\": 0", ", \"stepLimit\": -5")) {
            postJson("/sort/numbers", "{\"data\": [4, 1, 3, 2], \"algorithms\": [\"bubble-sort\"]" + limit + "}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].data", contains(1, 2, 3, 4)));
        }
    }

    @Test
    void listsSixAvailableAlgorithms() throws Exception {
        mvc.perform(get("/sort/algorithms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", containsInAnyOrder(ALGORITHMS)));
    }

    @Test
    void returnsSortedDataAndTimeForEverySelectedAlgorithm() throws Exception {
        postJson("/sort/numbers", "{\"data\": [10, 2.5, 2.5, -1], \"algorithms\": " + allAlgorithmsJson() + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(ALGORITHMS.length)))
                .andExpect(jsonPath("$[*].algorithm", contains(ALGORITHMS)))
                .andExpect(result -> {
                    for (int index = 0; index < ALGORITHMS.length; index++) {
                        String path = "$[" + index + "]";
                        jsonPath(path + ".data", contains(-1, 2.5, 2.5, 10)).match(result);
                        jsonPath(path + ".order").value("ASCENDING").match(result);
                        jsonPath(path + ".timeMillis").value(greaterThanOrEqualTo(0.0), Double.class).match(result);
                    }
                });
    }

    @Test
    void sortsTextWithOneAlgorithm() throws Exception {
        postJson("/sort/text", "{\"data\": [\"2\", \"10\", \"ala\"], \"algorithms\": [\"heap-sort\"]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].data", contains("10", "2", "ala")));
    }

    @Test
    void sortsInDescendingOrderTakenFromTheBody() throws Exception {
        postJson("/sort/numbers", "{\"data\": [1, 3, 2], \"algorithms\": [\"merge-sort\"], \"order\": \"DESCENDING\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].data", contains(3, 2, 1)))
                .andExpect(jsonPath("$[0].order").value("DESCENDING"));
    }

    @Test
    void rejectsEmptyOrMissingData() throws Exception {
        for (String body : List.of("{\"data\": [], \"algorithms\": [\"heap-sort\"]}", "{\"algorithms\": [\"heap-sort\"]}")) {
            postJson("/sort/numbers", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Data to sort must not be empty"));
        }
    }

    @Test
    void rejectsNullElementsInData() throws Exception {
        postJson("/sort/numbers", "{\"data\": [1, null], \"algorithms\": [\"heap-sort\"]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Data must not contain null elements"));
    }

    @Test
    void rejectsMissingOrEmptyAlgorithmSelection() throws Exception {
        for (String body : List.of("{\"data\": [1]}", "{\"data\": [1], \"algorithms\": []}")) {
            postJson("/sort/numbers", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("At least one sorting algorithm must be selected"));
        }
    }

    @Test
    void rejectsDuplicateUnknownOrNullAlgorithms() throws Exception {
        for (String algorithms : List.of("[\"heap-sort\", \"heap-sort\"]", "[\"heap-sort\", \"unknown\"]", "[null]")) {
            postJson("/sort/numbers", "{\"data\": [1], \"algorithms\": " + algorithms + "}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").isString());
        }
    }

    @Test
    void rejectsBodyThatIsNotValidJsonOrHasWrongTypes() throws Exception {
        List<String> bodies = List.of(
                "not json",
                "[1, 2, 3]",
                "{\"data\": [1], \"algorithms\": [\"heap-sort\"], \"order\": \"UP\"}",
                "{\"data\": [\"abc\"], \"algorithms\": [\"heap-sort\"]}");
        for (String body : bodies) {
            postJson("/sort/numbers", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error", containsString("Request body must be JSON")));
        }
    }
}
