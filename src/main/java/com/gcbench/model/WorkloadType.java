package com.gcbench.model;

public enum WorkloadType {

    HIGH_ALLOCATION_RATE("High Allocation Rate",
            "Rapid allocation of short-lived objects (64B-8KB) to stress young generation collection"),
    LONG_LIVED_OBJECTS("Long-Lived Objects",
            "Builds large in-memory data structures that survive many GC cycles with continuous mutation"),
    MIXED("Mixed Workload",
            "Combines short-lived allocations, LRU cache, and periodic large batch processing"),
    LARGE_OBJECT_ALLOCATION("Large Object Allocation",
            "Allocates 1-32MB arrays to stress humongous region handling and large object paths"),
    FRAGMENTATION_STRESS("Fragmentation Stress",
            "Creates fragmented heap with varying object sizes and selective retention");

    private final String displayName;
    private final String description;

    WorkloadType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
