package com.gcbench.model;

import java.time.LocalDateTime;

public class BenchmarkResult {

    private GcAlgorithm gcAlgorithm;
    private WorkloadType workloadType;
    private BenchmarkRequest request;
    private GcMetrics metrics;
    private String jvmVersion;
    private String jvmFlags;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean success;
    private String errorMessage;

    public BenchmarkResult() {}

    public BenchmarkResult(GcAlgorithm gcAlgorithm, WorkloadType workloadType,
                           BenchmarkRequest request, GcMetrics metrics,
                           String jvmVersion, String jvmFlags,
                           LocalDateTime startTime, LocalDateTime endTime,
                           boolean success, String errorMessage) {
        this.gcAlgorithm = gcAlgorithm;
        this.workloadType = workloadType;
        this.request = request;
        this.metrics = metrics;
        this.jvmVersion = jvmVersion;
        this.jvmFlags = jvmFlags;
        this.startTime = startTime;
        this.endTime = endTime;
        this.success = success;
        this.errorMessage = errorMessage;
    }

    public GcAlgorithm getGcAlgorithm() { return gcAlgorithm; }
    public WorkloadType getWorkloadType() { return workloadType; }
    public BenchmarkRequest getRequest() { return request; }
    public GcMetrics getMetrics() { return metrics; }
    public String getJvmVersion() { return jvmVersion; }
    public String getJvmFlags() { return jvmFlags; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public boolean isSuccess() { return success; }
    public String getErrorMessage() { return errorMessage; }
}
