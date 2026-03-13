package com.gcbench.service;

import com.gcbench.model.*;
import com.gcbench.util.GcFlagResolver;
import com.gcbench.util.JsonResultSerializer;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class SubProcessLauncher {

    public BenchmarkResult launch(GcAlgorithm algorithm, BenchmarkRequest request) {
        if (!GcFlagResolver.isAvailable(algorithm)) {
            return errorResult(algorithm, request,
                    algorithm.getDisplayName() + " is not available on this JVM");
        }

        try {
            String javaBin = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
            String classpath = System.getProperty("java.class.path");

            List<String> command = new ArrayList<>();
            command.add(javaBin);

            int heapMb = request.getHeapSizeMb() > 0 ? request.getHeapSizeMb() : 512;
            command.add("-Xms" + heapMb + "m");
            command.add("-Xmx" + heapMb + "m");

            command.addAll(Arrays.asList(algorithm.getJvmFlags()));

            // Enable GC logging to stderr
            command.add("-Xlog:gc*:stderr:time,level,tags");

            // Classpath and main class
            if (!classpath.contains(java.io.File.pathSeparator)
                    && classpath.endsWith(".jar") && classpath.contains("gc-benchmark")) {
                command.add("-Dloader.main=com.gcbench.runner.StandaloneBenchmarkRunner");
                command.add("-cp");
                command.add(classpath);
                command.add("org.springframework.boot.loader.PropertiesLauncher");
            } else {
                command.add("-cp");
                command.add(classpath);
                command.add("com.gcbench.runner.StandaloneBenchmarkRunner");
            }

            command.add(request.getWorkloadType().name());
            command.add(String.valueOf(request.getDurationSeconds()));
            command.add(String.valueOf(request.getThreads()));
            command.add(algorithm.name());

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(false);

            Process process = pb.start();

            CompletableFuture<String> stdoutFuture = CompletableFuture.supplyAsync(
                    () -> readStream(process.getInputStream()));
            CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(
                    () -> readStream(process.getErrorStream()));

            int timeoutSeconds = request.getDurationSeconds() + 63;
            boolean exited = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);

            if (!exited) {
                process.destroyForcibly();
                return errorResult(algorithm, request, "Process timed out after " + timeoutSeconds + "s");
            }

            String stdout = stdoutFuture.get(5, TimeUnit.SECONDS);
            String stderr = stderrFuture.get(5, TimeUnit.SECONDS);

            if (process.exitValue() != 0) {
                if (stdout != null && !stdout.isBlank() && stdout.trim().startsWith("{")) {
                    try {
                        return JsonResultSerializer.deserialize(stdout.trim());
                    } catch (Exception ignored) {
                    }
                }
                return errorResult(algorithm, request,
                        "Exit code " + process.exitValue() + ": " + truncate(stderr, 500));
            }

            if (stdout == null || stdout.isBlank()) {
                return errorResult(algorithm, request, "Empty stdout from child process");
            }

            String jsonLine = findJsonLine(stdout);
            if (jsonLine == null) {
                return errorResult(algorithm, request, "No JSON result in stdout: " + truncate(stdout, 200));
            }

            return JsonResultSerializer.deserialize(jsonLine);

        } catch (Exception e) {
            return errorResult(algorithm, request, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private String readStream(InputStream is) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "";
        }
    }

    private String findJsonLine(String output) {
        for (String line : output.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
                return trimmed;
            }
        }
        return null;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }

    private BenchmarkResult errorResult(GcAlgorithm algorithm, BenchmarkRequest request, String error) {
        return new BenchmarkResult(
                algorithm, request.getWorkloadType(), request, null,
                System.getProperty("java.version"), "",
                LocalDateTime.now(), LocalDateTime.now(),
                false, error
        );
    }
}
