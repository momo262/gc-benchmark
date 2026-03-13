package com.gcbench.util;

import com.gcbench.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ConsoleReporter {

    private static final String SEPARATOR = repeat('=', 70);
    private static final String LINE = repeat('-', 70);

    public void printBenchmarkStart(GcAlgorithm algorithm, BenchmarkRequest request) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.printf("  GC Benchmark Starting%n");
        System.out.println(SEPARATOR);
        System.out.printf("  GC Algorithm : %s%n", algorithm.getDisplayName());
        System.out.printf("  Workload     : %s%n", request.getWorkloadType().getDisplayName());
        System.out.printf("  Duration     : %d seconds%n", request.getDurationSeconds());
        System.out.printf("  Heap Size    : %d MB%n", request.getHeapSizeMb());
        System.out.printf("  Threads      : %d%n", request.getThreads());
        System.out.println(LINE);
        System.out.println();
    }

    public void printBenchmarkResult(BenchmarkResult result) {
        GcMetrics m = result.getMetrics();
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.printf("  Benchmark Results - %s | %s%n",
                result.getGcAlgorithm().getDisplayName(),
                result.getWorkloadType().getDisplayName());
        System.out.println(SEPARATOR);
        System.out.println();
        System.out.printf("  %-30s | %s%n", "Metric", "Value");
        System.out.println("  " + LINE.substring(2));

        printRow("Total Pause Time", String.format("%d ms", m.getTotalPauseTimeMs()));
        printRow("Max Pause Time", String.format("%d ms", m.getMaxPauseTimeMs()));
        printRow("Avg Pause Time", String.format("%.2f ms", m.getAvgPauseTimeMs()));
        printRow("P95 Pause Time", String.format("%.2f ms", m.getP95PauseTimeMs()));
        printRow("P99 Pause Time", String.format("%.2f ms", m.getP99PauseTimeMs()));
        printRow("Throughput", String.format("%.2f%%", m.getThroughputPercent()));
        printRow("Young GC Count", String.valueOf(m.getYoungGcCount()));
        printRow("Old GC Count", String.valueOf(m.getOldGcCount()));
        printRow("Total GC Count", String.valueOf(m.getTotalGcCount()));
        printRow("Peak Heap Usage", formatBytes(m.getPeakHeapUsageBytes()));
        printRow("Avg Heap Usage", formatBytes(m.getAvgHeapUsageBytes()));
        printRow("Min Heap Usage", formatBytes(m.getMinHeapUsageBytes()));
        printRow("Allocation Rate", String.format("%.2f MB/s", m.getAllocationRateMbPerSec()));
        printRow("Total Allocated", formatBytes(m.getTotalAllocatedBytes()));
        printRow("Benchmark Duration", String.format("%d ms", m.getBenchmarkDurationMs()));

        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println();
    }

    public void printComparisonTable(ComparisonResult comparison) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.printf("  Comparison Results - %s%n",
                comparison.getWorkloadType().getDisplayName());
        System.out.println(SEPARATOR);
        System.out.println();

        Map<GcAlgorithm, GcMetrics> averaged = comparison.getAveragedMetrics();
        List<GcAlgorithm> algorithms = new ArrayList<>(averaged.keySet());

        System.out.printf("  %-22s", "Metric");
        for (GcAlgorithm algo : algorithms) {
            System.out.printf(" | %-16s", algo.getDisplayName());
        }
        System.out.println();
        System.out.println("  " + repeat('-', 22 + algorithms.size() * 19));

        printCompRow("Avg Pause (ms)", algorithms, averaged,
                m -> String.format("%.2f", m.getAvgPauseTimeMs()));
        printCompRow("Max Pause (ms)", algorithms, averaged,
                m -> String.format("%d", m.getMaxPauseTimeMs()));
        printCompRow("P99 Pause (ms)", algorithms, averaged,
                m -> String.format("%.2f", m.getP99PauseTimeMs()));
        printCompRow("Throughput (%)", algorithms, averaged,
                m -> String.format("%.2f", m.getThroughputPercent()));
        printCompRow("GC Count", algorithms, averaged,
                m -> String.format("%d", m.getTotalGcCount()));
        printCompRow("Peak Heap (MB)", algorithms, averaged,
                m -> String.format("%d", m.getPeakHeapUsageBytes() / (1024 * 1024)));
        printCompRow("Alloc Rate (MB/s)", algorithms, averaged,
                m -> String.format("%.1f", m.getAllocationRateMbPerSec()));

        System.out.println();
        if (comparison.getLowestLatencyWinner() != null) {
            System.out.printf("  Lowest Latency     : %s%n",
                    comparison.getLowestLatencyWinner().getDisplayName());
        }
        if (comparison.getHighestThroughputWinner() != null) {
            System.out.printf("  Highest Throughput  : %s%n",
                    comparison.getHighestThroughputWinner().getDisplayName());
        }
        if (comparison.getLowestFootprintWinner() != null) {
            System.out.printf("  Lowest Footprint   : %s%n",
                    comparison.getLowestFootprintWinner().getDisplayName());
        }
        System.out.println();
        System.out.printf("  Total comparison time: %d ms%n", comparison.getTotalComparisonTimeMs());
        System.out.println(SEPARATOR);
        System.out.println();
    }

    public void printProgress(GcAlgorithm algorithm, int iteration, int totalIterations) {
        System.out.printf("  [Comparison] Running %s - iteration %d/%d...%n",
                algorithm.getDisplayName(), iteration, totalIterations);
    }

    private void printRow(String metric, String value) {
        System.out.printf("  %-30s | %s%n", metric, value);
    }

    private void printCompRow(String metric, List<GcAlgorithm> algorithms,
                              Map<GcAlgorithm, GcMetrics> averaged,
                              java.util.function.Function<GcMetrics, String> formatter) {
        System.out.printf("  %-22s", metric);
        for (GcAlgorithm algo : algorithms) {
            GcMetrics m = averaged.get(algo);
            System.out.printf(" | %-16s", m != null ? formatter.apply(m) : "N/A");
        }
        System.out.println();
    }

    private String formatBytes(long bytes) {
        if (bytes >= 1024L * 1024 * 1024) {
            return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
        } else if (bytes >= 1024L * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        } else if (bytes >= 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        }
        return bytes + " B";
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
