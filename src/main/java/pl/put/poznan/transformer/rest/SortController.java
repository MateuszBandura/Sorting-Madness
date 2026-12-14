package pl.put.poznan.transformer.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.transformer.logic.AlgorithmRegistry;
import pl.put.poznan.transformer.logic.SortResult;
import pl.put.poznan.transformer.logic.SortService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * REST API for sorting. Requests and responses are JSON.
 * <p>
 * Numbers are sorted numerically ({@code POST /sort/numbers}) and text lexicographically
 * ({@code POST /sort/text}). The request body is a {@link SortRequestBody}; the response holds one
 * {@link SortResult} per selected algorithm, with the sorted data and the execution time.
 * Invalid requests get HTTP 400 with a JSON {@code error} message.
 */
@RestController
@RequestMapping("/sort")
public class SortController {
    private static final Logger logger = LoggerFactory.getLogger(SortController.class);

    /** Algorithms for numbers; also the source of the algorithm names listed by the API. */
    private final AlgorithmRegistry<BigDecimal> numberAlgorithms = AlgorithmRegistry.standard();
    /** Runs and times the algorithms on numbers. */
    private final SortService<BigDecimal> numberSorting = new SortService<>(numberAlgorithms);
    /** Runs and times the algorithms on text. */
    private final SortService<String> textSorting = new SortService<>(AlgorithmRegistry.<String>standard());

    /**
     * Lists the names of the algorithms that requests may select.
     *
     * @return names of all available algorithms
     */
    @GetMapping("/algorithms")
    public Set<String> algorithms() {
        return numberAlgorithms.getNames();
    }

    /**
     * Sorts numbers with every selected algorithm.
     *
     * @param body data and sorting parameters
     * @return one result per selected algorithm, in the order of the request
     */
    @PostMapping("/numbers")
    public List<SortResult<BigDecimal>> sortNumbers(@RequestBody SortRequestBody<BigDecimal> body) {
        logger.info("Received POST /sort/numbers request: algorithms={}, elements={}, order={}, stepLimit={}",
                body.getAlgorithms(),
                body.getData() == null ? 0 : body.getData().size(),
                body.getOrder(),
                body.getStepLimit());
        return numberSorting.sort(body.toSortRequest());
    }

    /**
     * Sorts text lexicographically with every selected algorithm.
     *
     * @param body data and sorting parameters
     * @return one result per selected algorithm, in the order of the request
     */
    @PostMapping("/text")
    public List<SortResult<String>> sortText(@RequestBody SortRequestBody<String> body) {
        logger.info("Received POST /sort/text request: algorithms={}, elements={}, order={}, stepLimit={}",
                body.getAlgorithms(),
                body.getData() == null ? 0 : body.getData().size(),
                body.getOrder(),
                body.getStepLimit());
        return textSorting.sort(body.toSortRequest());
    }

    /**
     * Turns validation errors from the logic layer into HTTP 400.
     *
     * @param exception the validation error
     * @return JSON with the error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalidRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }

    /**
     * Turns a body that is not valid JSON, or has values of the wrong type, into HTTP 400.
     *
     * @param exception the parsing error
     * @return JSON with a description of the expected body
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> unreadableRequest(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(Map.of("error",
                "Request body must be JSON like {\"data\": [...], \"algorithms\": [\"bubble-sort\"], "
                        + "\"order\": \"ASCENDING\" or \"DESCENDING\", \"stepLimit\": 0} with values of the right type"));
    }
}
