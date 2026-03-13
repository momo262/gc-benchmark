package com.gcbench.model;

import java.util.Map;

public class GcEvent {

    private String gcName;
    private String gcAction;
    private String gcCause;
    private long durationMs;
    private long startTimeMs;
    private Map<String, Long> memoryBeforeBytes;
    private Map<String, Long> memoryAfterBytes;

    public GcEvent() {}

    public GcEvent(String gcName, String gcAction, String gcCause,
                   long durationMs, long startTimeMs,
                   Map<String, Long> memoryBeforeBytes,
                   Map<String, Long> memoryAfterBytes) {
        this.gcName = gcName;
        this.gcAction = gcAction;
        this.gcCause = gcCause;
        this.durationMs = durationMs;
        this.startTimeMs = startTimeMs;
        this.memoryBeforeBytes = memoryBeforeBytes;
        this.memoryAfterBytes = memoryAfterBytes;
    }

    public String getGcName() { return gcName; }
    public String getGcAction() { return gcAction; }
    public String getGcCause() { return gcCause; }
    public long getDurationMs() { return durationMs; }
    public long getStartTimeMs() { return startTimeMs; }
    public Map<String, Long> getMemoryBeforeBytes() { return memoryBeforeBytes; }
    public Map<String, Long> getMemoryAfterBytes() { return memoryAfterBytes; }
}
