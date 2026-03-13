package com.gcbench.service;

import com.gcbench.model.*;
import com.gcbench.util.ConsoleReporter;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ComparisonService {

    private final SubProcessLauncher launcher;
    private final ConsoleReporter reporter;

    public ComparisonService(SubProcessLauncher launcher, ConsoleReporter reporter) {
        this.launcher = launcher;
        this.reporter = reporter;
    }

    public ComparisonResult runComparison(ComparisonRequest request) {
        long comparisonStartNanos = System.nanoTime();
        Map<GcAlgorithm, List<BenchmarkResult>> allResults = new LinkedHashMap<>();

        for (GcAlgorithm algo : request.getAlgorithms()) {
            List<BenchmarkResult> iterations = new ArrayList<>();

            for (int i = 0; i < request.getIterations(); i++) {
                reporter.printProgress(algo, i + 1, request.getIterations());

                BenchmarkRequest benchRequest = new BenchmarkRequest(
                        request.getWorkloadType(),
                        request.getDurationSeconds(),
                        request.getHeapSizeMb(),
                        request.getThreads()
                );

                BenchmarkResult result = launcher.launch(algo, benchRequest);
                iterations.add(result);

                if (result.isSuccess() && result.getMetrics() != null) {
                    reporter.printBenchmarkResult(result);
                } else {
                    System.out.printf("  [WARNING] %s failed: %s%n",
                            algo.getDisplayName(), result.getErrorMessage());
                }
            }

            allResults.put(algo, iterations);
        }

        Map<GcAlgorithm, GcMetrics> averaged = computeAverages(allResults);

        GcAlgorithm latencyWinner = findMinBy(averaged, GcMetrics::getP99PauseTimeMs);
        GcAlgorithm throughputWinner = findMaxBy(averaged, GcMetrics::getThroughputPercent);
        GcAlgorithm footprintWinner = findMinBy(averaged, m -> (double) m.getPeakHeapUsageBytes());

        long totalTimeMs = (System.nanoTime() - comparisonStartNanos) / 1_000_000;

        ComparisonResult comparison = new ComparisonResult(
                request.getWorkloadType(), request, allResults, averaged,
                latencyWinner, throughputWinner, footprintWinner,
                LocalDateTime.now(), totalTimeMs
        );

        reporter.printComparisonTable(comparison);
        return comparison;
    }

    private Map<GcAlgorithm, GcMetrics> computeAverages(
            Map<GcAlgorithm, List<BenchmarkResult>> allResults) {
        Map<GcAlgorithm, GcMetrics> averaged = new LinkedHashMap<>();

        for (var entry : allResults.entrySet()) {
            List<GcMetrics> successfulMetrics = entry.getValue().stream()
                    .filter(BenchmarkResult::isSuccess)
                    .map(BenchmarkResult::getMetrics)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (successfulMetrics.isEmpty()) continue;

            long totalPauseTimeMs = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getTotalPauseTimeMs));
            long maxPauseTimeMs = successfulMetrics.stream()
                    .mapToLong(GcMetrics::getMaxPauseTimeMs).max().orElse(0);
            double avgPauseTimeMs = successfulMetrics.stream()
                    .mapToDouble(GcMetrics::getAvgPauseTimeMs).average().orElse(0);
            double p99PauseTimeMs = successfulMetrics.stream()
                    .mapToDouble(GcMetrics::getP99PauseTimeMs).average().orElse(0);
            double p95PauseTimeMs = successfulMetrics.stream()
                    .mapToDouble(GcMetrics::getP95PauseTimeMs).average().orElse(0);
            double throughputPercent = successfulMetrics.stream()
                    .mapToDouble(GcMetrics::getThroughputPercent).average().orElse(0);
            long youngGcCount = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getYoungGcCount));
            long oldGcCount = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getOldGcCount));
            long totalGcCount = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getTotalGcCount));
            long peakHeapUsageBytes = successfulMetrics.stream()
                    .mapToLong(GcMetrics::getPeakHeapUsageBytes).max().orElse(0);
            long avgHeapUsageBytes = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getAvgHeapUsageBytes));
            long minHeapUsageBytes = successfulMetrics.stream()
                    .mapToLong(GcMetrics::getMinHeapUsageBytes).min().orElse(0);
            double allocationRateMbPerSec = successfulMetrics.stream()
                    .mapToDouble(GcMetrics::getAllocationRateMbPerSec).average().orElse(0);
            long totalAllocatedBytes = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getTotalAllocatedBytes));
            long benchmarkDurationMs = avg(successfulMetrics.stream()
                    .mapToLong(GcMetrics::getBenchmarkDurationMs));

            averaged.put(entry.getKey(), new GcMetrics(
                    totalPauseTimeMs, maxPauseTimeMs, avgPauseTimeMs,
                    p99PauseTimeMs, p95PauseTimeMs, throughputPercent,
                    youngGcCount, oldGcCount, totalGcCount,
                    peakHeapUsageBytes, avgHeapUsageBytes, minHeapUsageBytes,
                    allocationRateMbPerSec, totalAllocatedBytes,
                    Collections.emptyList(), Collections.emptyList(),
                    benchmarkDurationMs
            ));
        }

        return averaged;
    }

    private long avg(java.util.stream.LongStream stream) {
        return (long) stream.average().orElse(0);
    }

    private GcAlgorithm findMinBy(Map<GcAlgorithm, GcMetrics> averaged,
                                   java.util.function.ToDoubleFunction<GcMetrics> extractor) {
        return averaged.entrySet().stream()
                .min(Comparator.comparingDouble(e -> extractor.applyAsDouble(e.getValue())))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private GcAlgorithm findMaxBy(Map<GcAlgorithm, GcMetrics> averaged,
                                   java.util.function.ToDoubleFunction<GcMetrics> extractor) {
        return averaged.entrySet().stream()
                .max(Comparator.comparingDouble(e -> extractor.applyAsDouble(e.getValue())))
                .map(Map.Entry::getKey)
                .orElse(null);
    }
}
