package com.gcbench.model;

import java.util.List;

public class GcMetrics {

    private long totalPauseTimeMs;
    private long maxPauseTimeMs;
    private double avgPauseTimeMs;
    private double p99PauseTimeMs;
    private double p95PauseTimeMs;
    private double throughputPercent;
    private long youngGcCount;
    private long oldGcCount;
    private long totalGcCount;
    private long peakHeapUsageBytes;
    private long avgHeapUsageBytes;
    private long minHeapUsageBytes;
    private double allocationRateMbPerSec;
    private long totalAllocatedBytes;
    private List<GcEvent> gcEvents;
    private List<HeapSnapshot> heapSnapshots;
    private long benchmarkDurationMs;

    public GcMetrics() {}

    public GcMetrics(long totalPauseTimeMs, long maxPauseTimeMs,
                     double avgPauseTimeMs, double p99PauseTimeMs,
                     double p95PauseTimeMs, double throughputPercent,
                     long youngGcCount, long oldGcCount, long totalGcCount,
                     long peakHeapUsageBytes, long avgHeapUsageBytes,
                     long minHeapUsageBytes, double allocationRateMbPerSec,
                     long totalAllocatedBytes, List<GcEvent> gcEvents,
                     List<HeapSnapshot> heapSnapshots, long benchmarkDurationMs) {
        this.totalPauseTimeMs = totalPauseTimeMs;
        this.maxPauseTimeMs = maxPauseTimeMs;
        this.avgPauseTimeMs = avgPauseTimeMs;
        this.p99PauseTimeMs = p99PauseTimeMs;
        this.p95PauseTimeMs = p95PauseTimeMs;
        this.throughputPercent = throughputPercent;
        this.youngGcCount = youngGcCount;
        this.oldGcCount = oldGcCount;
        this.totalGcCount = totalGcCount;
        this.peakHeapUsageBytes = peakHeapUsageBytes;
        this.avgHeapUsageBytes = avgHeapUsageBytes;
        this.minHeapUsageBytes = minHeapUsageBytes;
        this.allocationRateMbPerSec = allocationRateMbPerSec;
        this.totalAllocatedBytes = totalAllocatedBytes;
        this.gcEvents = gcEvents;
        this.heapSnapshots = heapSnapshots;
        this.benchmarkDurationMs = benchmarkDurationMs;
    }

    public long getTotalPauseTimeMs() { return totalPauseTimeMs; }
    public long getMaxPauseTimeMs() { return maxPauseTimeMs; }
    public double getAvgPauseTimeMs() { return avgPauseTimeMs; }
    public double getP99PauseTimeMs() { return p99PauseTimeMs; }
    public double getP95PauseTimeMs() { return p95PauseTimeMs; }
    public double getThroughputPercent() { return throughputPercent; }
    public long getYoungGcCount() { return youngGcCount; }
    public long getOldGcCount() { return oldGcCount; }
    public long getTotalGcCount() { return totalGcCount; }
    public long getPeakHeapUsageBytes() { return peakHeapUsageBytes; }
    public long getAvgHeapUsageBytes() { return avgHeapUsageBytes; }
    public long getMinHeapUsageBytes() { return minHeapUsageBytes; }
    public double getAllocationRateMbPerSec() { return allocationRateMbPerSec; }
    public long getTotalAllocatedBytes() { return totalAllocatedBytes; }
    public List<GcEvent> getGcEvents() { return gcEvents; }
    public List<HeapSnapshot> getHeapSnapshots() { return heapSnapshots; }
    public long getBenchmarkDurationMs() { return benchmarkDurationMs; }
}
