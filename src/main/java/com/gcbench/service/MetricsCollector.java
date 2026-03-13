package com.gcbench.service;

import com.gcbench.model.GcEvent;
import com.gcbench.model.GcMetrics;
import com.gcbench.model.HeapSnapshot;
import com.sun.management.GarbageCollectionNotificationInfo;
import com.sun.management.GcInfo;

import javax.management.Notification;
import javax.management.NotificationEmitter;
import javax.management.NotificationListener;
import javax.management.openmbean.CompositeData;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryUsage;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class MetricsCollector {

    private final List<GcEvent> gcEvents = new CopyOnWriteArrayList<>();
    private final List<HeapSnapshot> heapSnapshots = new CopyOnWriteArrayList<>();
    private final List<NotificationListener> registeredListeners = new ArrayList<>();
    private ScheduledExecutorService heapPoller;
    private long allocationBaselineBytes;

    public void startCollection() {
        gcEvents.clear();
        heapSnapshots.clear();
        registeredListeners.clear();

        // Register GC notification listeners
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            if (gcBean instanceof NotificationEmitter) {
                NotificationEmitter emitter = (NotificationEmitter) gcBean;
                NotificationListener listener = this::handleGcNotification;
                emitter.addNotificationListener(listener, null, null);
                registeredListeners.add(listener);
            }
        }

        // Record allocation baseline
        allocationBaselineBytes = estimateTotalAllocated();

        // Start heap snapshot polling at 100ms intervals
        heapPoller = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "heap-poller");
            t.setDaemon(true);
            return t;
        });
        heapPoller.scheduleAtFixedRate(this::sampleHeap, 0, 100, TimeUnit.MILLISECONDS);
    }

    public GcMetrics stopAndComputeMetrics(long benchmarkDurationMs) {
        // Stop heap polling
        if (heapPoller != null) {
            heapPoller.shutdownNow();
        }

        // Remove GC notification listeners
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        int listenerIdx = 0;
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            if (gcBean instanceof NotificationEmitter && listenerIdx < registeredListeners.size()) {
                NotificationEmitter emitter = (NotificationEmitter) gcBean;
                try {
                    emitter.removeNotificationListener(registeredListeners.get(listenerIdx));
                } catch (Exception ignored) {
                }
                listenerIdx++;
            }
        }

        // Compute metrics from collected data
        return computeMetrics(benchmarkDurationMs);
    }

    private void handleGcNotification(Notification notification, Object handback) {
        if (!notification.getType().equals(GarbageCollectionNotificationInfo.GARBAGE_COLLECTION_NOTIFICATION)) {
            return;
        }

        GarbageCollectionNotificationInfo info = GarbageCollectionNotificationInfo.from(
                (CompositeData) notification.getUserData());
        GcInfo gcInfo = info.getGcInfo();

        Map<String, Long> memBefore = new HashMap<>();
        Map<String, Long> memAfter = new HashMap<>();

        gcInfo.getMemoryUsageBeforeGc().forEach((pool, usage) ->
                memBefore.put(pool, usage.getUsed()));
        gcInfo.getMemoryUsageAfterGc().forEach((pool, usage) ->
                memAfter.put(pool, usage.getUsed()));

        gcEvents.add(new GcEvent(
                info.getGcName(),
                info.getGcAction(),
                info.getGcCause(),
                gcInfo.getDuration(),
                gcInfo.getStartTime(),
                memBefore,
                memAfter
        ));
    }

    private void sampleHeap() {
        try {
            MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            MemoryUsage nonHeap = ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage();
            heapSnapshots.add(new HeapSnapshot(
                    System.currentTimeMillis(),
                    heap.getUsed(),
                    heap.getCommitted(),
                    heap.getMax(),
                    nonHeap.getUsed()
            ));
        } catch (Exception ignored) {
        }
    }

    private long estimateTotalAllocated() {
        long total = 0;
        try {
            com.sun.management.ThreadMXBean threadMXBean =
                    (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
            long[] threadIds = threadMXBean.getAllThreadIds();
            for (long id : threadIds) {
                long allocated = threadMXBean.getThreadAllocatedBytes(id);
                if (allocated > 0) {
                    total += allocated;
                }
            }
        } catch (Exception e) {
            for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
                if (pool.getType() == java.lang.management.MemoryType.HEAP) {
                    total += pool.getUsage().getUsed();
                }
            }
        }
        return total;
    }

    private GcMetrics computeMetrics(long benchmarkDurationMs) {
        // Pause time analysis
        List<Long> pauseTimes = gcEvents.stream()
                .map(GcEvent::getDurationMs)
                .sorted()
                .collect(Collectors.toList());

        long totalPauseTimeMs = pauseTimes.stream().mapToLong(Long::longValue).sum();
        long maxPauseTimeMs = pauseTimes.isEmpty() ? 0 : pauseTimes.get(pauseTimes.size() - 1);
        double avgPauseTimeMs = pauseTimes.isEmpty() ? 0 :
                (double) totalPauseTimeMs / pauseTimes.size();
        double p99PauseTimeMs = percentile(pauseTimes, 99);
        double p95PauseTimeMs = percentile(pauseTimes, 95);

        // Throughput
        double throughputPercent = benchmarkDurationMs > 0
                ? (double) (benchmarkDurationMs - totalPauseTimeMs) / benchmarkDurationMs * 100.0
                : 100.0;

        // GC event counts
        long youngGcCount = gcEvents.stream()
                .filter(e -> e.getGcAction() != null && e.getGcAction().contains("minor"))
                .count();
        if (youngGcCount == 0) {
            youngGcCount = gcEvents.stream()
                    .filter(e -> isYoungGc(e.getGcName()))
                    .count();
        }
        long totalGcCount = gcEvents.size();
        long oldGcCount = totalGcCount - youngGcCount;

        // Heap usage stats
        long peakHeapUsageBytes = heapSnapshots.stream()
                .mapToLong(HeapSnapshot::getUsedHeapBytes)
                .max().orElse(0);
        long minHeapUsageBytes = heapSnapshots.stream()
                .mapToLong(HeapSnapshot::getUsedHeapBytes)
                .min().orElse(0);
        long avgHeapUsageBytes = (long) heapSnapshots.stream()
                .mapToLong(HeapSnapshot::getUsedHeapBytes)
                .average().orElse(0);

        // Allocation rate
        long currentAllocated = estimateTotalAllocated();
        long totalAllocatedBytes = Math.max(0, currentAllocated - allocationBaselineBytes);
        double allocationRateMbPerSec = benchmarkDurationMs > 0
                ? (double) totalAllocatedBytes / (1024 * 1024) / (benchmarkDurationMs / 1000.0)
                : 0;

        return new GcMetrics(
                totalPauseTimeMs, maxPauseTimeMs, avgPauseTimeMs,
                p99PauseTimeMs, p95PauseTimeMs, throughputPercent,
                youngGcCount, oldGcCount, totalGcCount,
                peakHeapUsageBytes, avgHeapUsageBytes, minHeapUsageBytes,
                allocationRateMbPerSec, totalAllocatedBytes,
                new ArrayList<>(gcEvents), new ArrayList<>(heapSnapshots),
                benchmarkDurationMs
        );
    }

    private boolean isYoungGc(String gcName) {
        if (gcName == null) return false;
        String lower = gcName.toLowerCase();
        return lower.contains("young") || lower.contains("minor")
                || lower.contains("scavenge") || lower.contains("copy")
                || lower.contains("parnew") || lower.equals("zgc");
    }

    private double percentile(List<Long> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) return 0;
        if (sortedValues.size() == 1) return sortedValues.get(0);

        double rank = (percentile / 100.0) * (sortedValues.size() - 1);
        int lower = (int) Math.floor(rank);
        int upper = (int) Math.ceil(rank);

        if (lower == upper) return sortedValues.get(lower);

        double weight = rank - lower;
        return sortedValues.get(lower) * (1 - weight) + sortedValues.get(upper) * weight;
    }
}
