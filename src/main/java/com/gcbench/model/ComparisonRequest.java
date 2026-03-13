package com.gcbench.model;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import java.util.List;

public class ComparisonRequest {

    @NotEmpty
    private List<GcAlgorithm> algorithms;

    @NotNull
    private WorkloadType workloadType;

    @Min(1) @Max(300)
    private int durationSeconds = 30;

    @Min(64) @Max(8192)
    private int heapSizeMb = 512;

    @Min(1) @Max(32)
    private int threads = 4;

    @Min(1) @Max(5)
    private int iterations = 1;

    public ComparisonRequest() {}

    public ComparisonRequest(List<GcAlgorithm> algorithms, WorkloadType workloadType,
                             int durationSeconds, int heapSizeMb,
                             int threads, int iterations) {
        this.algorithms = algorithms;
        this.workloadType = workloadType;
        this.durationSeconds = durationSeconds > 0 ? durationSeconds : 30;
        this.heapSizeMb = heapSizeMb > 0 ? heapSizeMb : 512;
        this.threads = threads > 0 ? threads : 4;
        this.iterations = iterations > 0 ? iterations : 1;
    }

    public List<GcAlgorithm> getAlgorithms() { return algorithms; }
    public void setAlgorithms(List<GcAlgorithm> algorithms) { this.algorithms = algorithms; }
    public WorkloadType getWorkloadType() { return workloadType; }
    public void setWorkloadType(WorkloadType workloadType) { this.workloadType = workloadType; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public int getHeapSizeMb() { return heapSizeMb; }
    public void setHeapSizeMb(int heapSizeMb) { this.heapSizeMb = heapSizeMb; }
    public int getThreads() { return threads; }
    public void setThreads(int threads) { this.threads = threads; }
    public int getIterations() { return iterations; }
    public void setIterations(int iterations) { this.iterations = iterations; }
}
