package pl.put.poznan.transformer.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.transformer.logic.AlgorithmRegistry;
import pl.put.poznan.transformer.logic.SortOrder;
import pl.put.poznan.transformer.logic.SortRequest;
import pl.put.poznan.transformer.logic.SortResult;
import pl.put.poznan.transformer.logic.SortService;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/sort")
public class SortController {
    private final AlgorithmRegistry<BigDecimal> numberAlgorithms = AlgorithmRegistry.standard();
    private final SortService<BigDecimal> numberSorting = new SortService<>(numberAlgorithms);
    private final SortService<String> textSorting = new SortService<>(AlgorithmRegistry.<String>standard());

    @GetMapping("/algorithms")
    public Set<String> algorithms() {
        return numberAlgorithms.getNames();
    }

    @PostMapping("/numbers")
    public List<SortResult<BigDecimal>> sortNumbers(
            @RequestBody List<BigDecimal> data,
            @RequestParam("algorithm") List<String> algorithms,
            @RequestParam(defaultValue = "ASCENDING") SortOrder order) {
        return numberSorting.sort(createRequest(data, algorithms, order), Comparator.naturalOrder());
    }

    @PostMapping("/text")
    public List<SortResult<String>> sortText(
            @RequestBody List<String> data,
            @RequestParam("algorithm") List<String> algorithms,
            @RequestParam(defaultValue = "ASCENDING") SortOrder order) {
        return textSorting.sort(createRequest(data, algorithms, order), Comparator.naturalOrder());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalidRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }

    private <T> SortRequest<T> createRequest(List<T> data, List<String> algorithms, SortOrder order) {
        if (data.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Data must not contain null elements");
        }
        return new SortRequest<>(algorithms, data, order);
    }
}
