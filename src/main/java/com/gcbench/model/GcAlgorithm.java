package com.gcbench.model;

public enum GcAlgorithm {

    SERIAL("Serial GC", new String[]{"-XX:+UseSerialGC"}),
    PARALLEL("Parallel GC", new String[]{"-XX:+UseParallelGC"}),
    G1("G1 GC", new String[]{"-XX:+UseG1GC"}),
    CMS("CMS GC", new String[]{"-XX:+UseConcMarkSweepGC"}),
    ZGC("ZGC", new String[]{"-XX:+UnlockExperimentalVMOptions", "-XX:+UseZGC"}),
    SHENANDOAH("Shenandoah GC", new String[]{"-XX:+UnlockExperimentalVMOptions", "-XX:+UseShenandoahGC"}),
    EPSILON("Epsilon GC", new String[]{"-XX:+UnlockExperimentalVMOptions", "-XX:+UseEpsilonGC"});

    private final String displayName;
    private final String[] jvmFlags;

    GcAlgorithm(String displayName, String[] jvmFlags) {
        this.displayName = displayName;
        this.jvmFlags = jvmFlags;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String[] getJvmFlags() {
        return jvmFlags.clone();
    }
}
