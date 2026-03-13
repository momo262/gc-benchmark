package com.gcbench.workload;

public interface Workload {

    /**
     * Run the workload for the specified duration.
     *
     * @param durationSeconds how long to run
     * @param threads         number of worker threads
     */
    void execute(int durationSeconds, int threads);

    String getName();

    String getDescription();
}
