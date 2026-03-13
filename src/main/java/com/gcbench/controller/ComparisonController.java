package com.gcbench.controller;

import com.gcbench.model.ComparisonRequest;
import com.gcbench.model.ComparisonResult;
import com.gcbench.model.GcAlgorithm;
import com.gcbench.service.ComparisonService;
import com.gcbench.util.GcFlagResolver;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comparison")
public class ComparisonController {

    private final ComparisonService comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @PostMapping("/run")
    public ComparisonResult runComparison(@Valid @RequestBody ComparisonRequest request) {
        return comparisonService.runComparison(request);
    }

    @GetMapping("/algorithms")
    public List<Map<String, Object>> getAlgorithms() {
        return Arrays.stream(GcAlgorithm.values())
                .map(algo -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", algo.name());
                    m.put("displayName", algo.getDisplayName());
                    m.put("jvmFlags", algo.getJvmFlags());
                    m.put("available", GcFlagResolver.isAvailable(algo));
                    return m;
                })
                .collect(Collectors.toList());
    }
}
