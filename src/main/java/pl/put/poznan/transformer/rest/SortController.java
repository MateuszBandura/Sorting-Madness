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
import java.util.List;
import java.util.Map;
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
            @RequestParam(name = "algorithm", defaultValue = "") List<String> algorithms,
            @RequestParam(name = "order", defaultValue = "ASCENDING") SortOrder order,
            @RequestParam(name = "stepLimit", defaultValue = "0") int stepLimit) {
        return numberSorting.sort(new SortRequest<>(algorithms, data, order, stepLimit));
    }

    @PostMapping("/text")
    public List<SortResult<String>> sortText(
            @RequestBody List<String> data,
            @RequestParam(name = "algorithm", defaultValue = "") List<String> algorithms,
            @RequestParam(name = "order", defaultValue = "ASCENDING") SortOrder order,
            @RequestParam(name = "stepLimit", defaultValue = "0") int stepLimit) {
        return textSorting.sort(new SortRequest<>(algorithms, data, order, stepLimit));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalidRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }
}
