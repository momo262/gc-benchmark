package com.gcbench.util;

import com.gcbench.model.GcAlgorithm;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class GcFlagResolver {

    private GcFlagResolver() {
    }

    /**
     * Check if a GC algorithm is available on the current JVM.
     * Shenandoah is not available on Oracle JDK.
     */
    public static boolean isAvailable(GcAlgorithm algorithm) {
        if (algorithm == GcAlgorithm.SHENANDOAH
                || algorithm == GcAlgorithm.ZGC
                || algorithm == GcAlgorithm.EPSILON) {
            return testGcFlag(algorithm.getJvmFlags());
        }
        return true;
    }

    private static boolean testGcFlag(String... flags) {
        try {
            String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            var command = new java.util.ArrayList<String>();
            command.add(javaBin);
            command.addAll(java.util.List.of(flags));
            command.add("-version");

            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean exited = process.waitFor(10, TimeUnit.SECONDS);
            if (!exited) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
