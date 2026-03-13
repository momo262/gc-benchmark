package com.gcbench.workload;

import com.gcbench.model.WorkloadType;

public final class WorkloadFactory {

    private WorkloadFactory() {
    }

    public static Workload create(WorkloadType type) {
        switch (type) {
            case HIGH_ALLOCATION_RATE: return new HighAllocationRateWorkload();
            case LONG_LIVED_OBJECTS: return new LongLivedObjectsWorkload();
            case MIXED: return new MixedWorkload();
            case LARGE_OBJECT_ALLOCATION: return new LargeObjectAllocationWorkload();
            case FRAGMENTATION_STRESS: return new FragmentationStressWorkload();
            default: throw new IllegalArgumentException("Unknown workload type: " + type);
        }
    }
}
