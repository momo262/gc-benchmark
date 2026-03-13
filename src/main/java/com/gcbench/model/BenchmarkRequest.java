package com.gcbench.model;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class BenchmarkRequest {

    @NotNull
    private WorkloadType workloadType;

    @Min(1) @Max(300)
    private int durationSeconds = 30;

    @Min(64) @Max(8192)
    private int heapSizeMb = 512;

    @Min(1) @Max(32)
    private int threads = 4;

    public BenchmarkRequest() {}

    public BenchmarkRequest(WorkloadType workloadType, int durationSeconds,
                            int heapSizeMb, int threads) {
        this.workloadType = workloadType;
        this.durationSeconds = durationSeconds > 0 ? durationSeconds : 30;
        this.heapSizeMb = heapSizeMb > 0 ? heapSizeMb : 512;
        this.threads = threads > 0 ? threads : 4;
    }

    public WorkloadType getWorkloadType() { return workloadType; }
    public void setWorkloadType(WorkloadType workloadType) { this.workloadType = workloadType; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public int getHeapSizeMb() { return heapSizeMb; }
    public void setHeapSizeMb(int heapSizeMb) { this.heapSizeMb = heapSizeMb; }
    public int getThreads() { return threads; }
    public void setThreads(int threads) { this.threads = threads; }
}
