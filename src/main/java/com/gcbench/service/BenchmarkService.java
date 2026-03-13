package com.gcbench.service;

import com.gcbench.model.*;
import com.gcbench.util.ConsoleReporter;
import com.gcbench.workload.Workload;
import com.gcbench.workload.WorkloadFactory;
import org.springframework.stereotype.Service;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BenchmarkService {

    private final ConsoleReporter consoleReporter;

    public BenchmarkService(ConsoleReporter consoleReporter) {
        this.consoleReporter = consoleReporter;
    }

    public BenchmarkResult runBenchmark(BenchmarkRequest request) {
        GcAlgorithm detectedGc = detectCurrentGcAlgorithm();
        Workload workload = WorkloadFactory.create(request.getWorkloadType());

        consoleReporter.printBenchmarkStart(detectedGc, request);

        MetricsCollector collector = new MetricsCollector();
        collector.startCollection();
        LocalDateTime startTime = LocalDateTime.now();
        long startNanos = System.nanoTime();

        try {
            workload.execute(request.getDurationSeconds(), request.getThreads());
        } catch (Exception e) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            GcMetrics metrics = collector.stopAndComputeMetrics(durationMs);
            return new BenchmarkResult(
                    detectedGc, request.getWorkloadType(), request, metrics,
                    System.getProperty("java.version"),
                    getJvmGcFlags(),
                    startTime, LocalDateTime.now(),
                    false, e.getMessage()
            );
        }

        long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
        GcMetrics metrics = collector.stopAndComputeMetrics(durationMs);

        BenchmarkResult result = new BenchmarkResult(
                detectedGc, request.getWorkloadType(), request, metrics,
                System.getProperty("java.version"),
                getJvmGcFlags(),
                startTime, LocalDateTime.now(),
                true, null
        );

        consoleReporter.printBenchmarkResult(result);
        return result;
    }

    public GcAlgorithm detectCurrentGcAlgorithm() {
        List<String> gcNames = ManagementFactory.getGarbageCollectorMXBeans().stream()
                .map(GarbageCollectorMXBean::getName)
                .collect(Collectors.toList());

        String joined = String.join(" ", gcNames).toLowerCase();

        if (joined.contains("epsilon")) return GcAlgorithm.EPSILON;
        if (joined.contains("shenandoah")) return GcAlgorithm.SHENANDOAH;
        if (joined.contains("zgc")) return GcAlgorithm.ZGC;
        if (joined.contains("g1")) return GcAlgorithm.G1;
        if (joined.contains("concur") || joined.contains("cms")) return GcAlgorithm.CMS;
        if (joined.contains("ps scavenge") || joined.contains("parallel")) return GcAlgorithm.PARALLEL;
        if (joined.contains("copy") || joined.contains("marksweepcompact")) return GcAlgorithm.SERIAL;

        // Default: try to detect from JVM args
        List<String> args = ManagementFactory.getRuntimeMXBean().getInputArguments();
        for (String arg : args) {
            if (arg.contains("UseSerialGC")) return GcAlgorithm.SERIAL;
            if (arg.contains("UseParallelGC")) return GcAlgorithm.PARALLEL;
            if (arg.contains("UseG1GC")) return GcAlgorithm.G1;
            if (arg.contains("UseConcMarkSweepGC")) return GcAlgorithm.CMS;
            if (arg.contains("UseZGC")) return GcAlgorithm.ZGC;
            if (arg.contains("UseShenandoahGC")) return GcAlgorithm.SHENANDOAH;
            if (arg.contains("UseEpsilonGC")) return GcAlgorithm.EPSILON;
        }

        return GcAlgorithm.G1;
    }

    public String getJvmGcFlags() {
        return String.join(" ", ManagementFactory.getRuntimeMXBean().getInputArguments());
    }
}
