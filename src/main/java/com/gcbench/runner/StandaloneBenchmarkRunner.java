package com.gcbench.runner;

import com.gcbench.model.*;
import com.gcbench.service.MetricsCollector;
import com.gcbench.util.JsonResultSerializer;
import com.gcbench.workload.Workload;
import com.gcbench.workload.WorkloadFactory;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;

/**
 * Non-Spring entry point for child JVM processes.
 * Runs a single workload benchmark and outputs JSON result to stdout.
 */
public class StandaloneBenchmarkRunner {

    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Usage: StandaloneBenchmarkRunner <workloadType> <durationSeconds> <threads> <gcAlgorithm>");
            System.exit(1);
        }

        WorkloadType workloadType = WorkloadType.valueOf(args[0]);
        int durationSeconds = Integer.parseInt(args[1]);
        int threads = Integer.parseInt(args[2]);
        GcAlgorithm algorithm = GcAlgorithm.valueOf(args[3]);

        try {
            Workload workload = WorkloadFactory.create(workloadType);

            // Warmup: 2-second run to stabilize JIT compilation
            workload.execute(2, threads);
            System.gc();
            Thread.sleep(1000);

            // Actual benchmark
            MetricsCollector collector = new MetricsCollector();
            collector.startCollection();
            LocalDateTime startTime = LocalDateTime.now();
            long startNanos = System.nanoTime();

            workload.execute(durationSeconds, threads);

            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            GcMetrics metrics = collector.stopAndComputeMetrics(durationMs);

            BenchmarkResult result = new BenchmarkResult(
                    algorithm,
                    workloadType,
                    new BenchmarkRequest(workloadType, durationSeconds, 0, threads),
                    metrics,
                    System.getProperty("java.version"),
                    String.join(" ", ManagementFactory.getRuntimeMXBean().getInputArguments()),
                    startTime,
                    LocalDateTime.now(),
                    true,
                    null
            );

            // Write JSON to stdout for parent process to read
            System.out.println(JsonResultSerializer.serialize(result));
            System.out.flush();
            System.exit(0);

        } catch (Exception e) {
            // Output error result as JSON
            BenchmarkResult errorResult = new BenchmarkResult(
                    algorithm, workloadType,
                    new BenchmarkRequest(workloadType, durationSeconds, 0, threads),
                    null,
                    System.getProperty("java.version"),
                    String.join(" ", ManagementFactory.getRuntimeMXBean().getInputArguments()),
                    LocalDateTime.now(), LocalDateTime.now(),
                    false, e.getMessage()
            );
            System.out.println(JsonResultSerializer.serialize(errorResult));
            System.out.flush();
            System.exit(1);
        }
    }
}
