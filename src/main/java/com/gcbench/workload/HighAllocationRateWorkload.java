package com.gcbench.workload;

import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Rapidly allocates and discards short-lived objects (64B to 8KB)
 * to stress young-generation garbage collection.
 */
public class HighAllocationRateWorkload implements Workload {

    private volatile long checksum;
    private final AtomicLong totalAllocated = new AtomicLong();

    @Override
    public void execute(int durationSeconds, int threads) {
        long deadlineNanos = System.nanoTime() + (long) durationSeconds * 1_000_000_000L;
        CountDownLatch latch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            Thread worker = new Thread(() -> {
                long localChecksum = 0;
                long localAllocated = 0;

                while (System.nanoTime() < deadlineNanos) {
                    // Allocate arrays of varying sizes
                    int size = ThreadLocalRandom.current().nextInt(64, 8192);
                    byte[] data = new byte[size];
                    Arrays.fill(data, (byte) 0xAB);
                    localChecksum ^= data[0] + data[size - 1];
                    localAllocated += size;

                    // Occasional larger allocations (simulate request objects)
                    if (ThreadLocalRandom.current().nextInt(100) < 5) {
                        Object[] objects = new Object[ThreadLocalRandom.current().nextInt(10, 50)];
                        for (int i = 0; i < objects.length; i++) {
                            objects[i] = new byte[ThreadLocalRandom.current().nextInt(128, 1024)];
                        }
                        localChecksum ^= objects.length;
                        localAllocated += objects.length * 500L; // approximate
                    }
                }

                checksum ^= localChecksum;
                totalAllocated.addAndGet(localAllocated);
                latch.countDown();
            }, "alloc-worker-" + t);
            worker.setDaemon(true);
            worker.start();
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public String getName() {
        return "High Allocation Rate";
    }

    @Override
    public String getDescription() {
        return "Rapid allocation of short-lived objects (64B-8KB) to stress young generation collection";
    }
}
