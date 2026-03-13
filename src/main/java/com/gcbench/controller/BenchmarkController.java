package com.gcbench.controller;

import com.gcbench.model.BenchmarkRequest;
import com.gcbench.model.BenchmarkResult;
import com.gcbench.model.WorkloadType;
import com.gcbench.service.BenchmarkService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/run")
    public BenchmarkResult runBenchmark(@Valid @RequestBody BenchmarkRequest request) {
        return benchmarkService.runBenchmark(request);
    }

    @GetMapping("/gc-info")
    public Map<String, Object> getGcInfo() {
        MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("detectedAlgorithm", benchmarkService.detectCurrentGcAlgorithm());
        info.put("gcBeanNames", ManagementFactory.getGarbageCollectorMXBeans().stream()
                .map(bean -> bean.getName()).collect(Collectors.toList()));
        info.put("jvmVersion", System.getProperty("java.version"));
        info.put("jvmVendor", System.getProperty("java.vm.vendor"));
        info.put("jvmFlags", ManagementFactory.getRuntimeMXBean().getInputArguments());
        info.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        info.put("maxHeapBytes", memBean.getHeapMemoryUsage().getMax());
        return info;
    }

    @GetMapping("/workloads")
    public List<Map<String, String>> getWorkloads() {
        return Arrays.stream(WorkloadType.values())
                .map(wt -> {
                    Map<String, String> m = new LinkedHashMap<>();
                    m.put("type", wt.name());
                    m.put("displayName", wt.getDisplayName());
                    m.put("description", wt.getDescription());
                    return m;
                })
                .collect(Collectors.toList());
    }
}
