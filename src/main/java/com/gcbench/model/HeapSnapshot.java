package com.gcbench.model;

public class HeapSnapshot {

    private long timestampMs;
    private long usedHeapBytes;
    private long committedHeapBytes;
    private long maxHeapBytes;
    private long usedNonHeapBytes;

    public HeapSnapshot() {}

    public HeapSnapshot(long timestampMs, long usedHeapBytes,
                        long committedHeapBytes, long maxHeapBytes,
                        long usedNonHeapBytes) {
        this.timestampMs = timestampMs;
        this.usedHeapBytes = usedHeapBytes;
        this.committedHeapBytes = committedHeapBytes;
        this.maxHeapBytes = maxHeapBytes;
        this.usedNonHeapBytes = usedNonHeapBytes;
    }

    public long getTimestampMs() { return timestampMs; }
    public long getUsedHeapBytes() { return usedHeapBytes; }
    public long getCommittedHeapBytes() { return committedHeapBytes; }
    public long getMaxHeapBytes() { return maxHeapBytes; }
    public long getUsedNonHeapBytes() { return usedNonHeapBytes; }
}
