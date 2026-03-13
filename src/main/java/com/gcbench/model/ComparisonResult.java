package com.gcbench.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ComparisonResult {

    private WorkloadType workloadType;
    private ComparisonRequest request;
    private Map<GcAlgorithm, List<BenchmarkResult>> results;
    private Map<GcAlgorithm, GcMetrics> averagedMetrics;
    private GcAlgorithm lowestLatencyWinner;
    private GcAlgorithm highestThroughputWinner;
    private GcAlgorithm lowestFootprintWinner;
    private LocalDateTime completedAt;
    private long totalComparisonTimeMs;

    public ComparisonResult() {}

    public ComparisonResult(WorkloadType workloadType, ComparisonRequest request,
                            Map<GcAlgorithm, List<BenchmarkResult>> results,
                            Map<GcAlgorithm, GcMetrics> averagedMetrics,
                            GcAlgorithm lowestLatencyWinner,
                            GcAlgorithm highestThroughputWinner,
                            GcAlgorithm lowestFootprintWinner,
                            LocalDateTime completedAt,
                            long totalComparisonTimeMs) {
        this.workloadType = workloadType;
        this.request = request;
        this.results = results;
        this.averagedMetrics = averagedMetrics;
        this.lowestLatencyWinner = lowestLatencyWinner;
        this.highestThroughputWinner = highestThroughputWinner;
        this.lowestFootprintWinner = lowestFootprintWinner;
        this.completedAt = completedAt;
        this.totalComparisonTimeMs = totalComparisonTimeMs;
    }

    public WorkloadType getWorkloadType() { return workloadType; }
    public ComparisonRequest getRequest() { return request; }
    public Map<GcAlgorithm, List<BenchmarkResult>> getResults() { return results; }
    public Map<GcAlgorithm, GcMetrics> getAveragedMetrics() { return averagedMetrics; }
    public GcAlgorithm getLowestLatencyWinner() { return lowestLatencyWinner; }
    public GcAlgorithm getHighestThroughputWinner() { return highestThroughputWinner; }
    public GcAlgorithm getLowestFootprintWinner() { return lowestFootprintWinner; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public long getTotalComparisonTimeMs() { return totalComparisonTimeMs; }
}
