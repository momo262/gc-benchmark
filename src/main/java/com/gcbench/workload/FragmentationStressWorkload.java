package com.gcbench.workload;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Creates a "swiss cheese" memory layout by allocating objects of wildly
 * varying sizes, retaining every Nth one, and freeing the rest.
 * Stresses compaction efficiency of the GC.
 */
public class FragmentationStressWorkload implements Workload {

    private static final int RETAIN_EVERY_N = 3;
    private static final int BATCH_SIZE = 100;
    private static final int MIN_SIZE = 128;
    private static final int MAX_SIZE = 65536;  // 64 KB
    private static final int MAX_RETAINED = 50_000;

    private volatile long checksum;

    @Override
    public void execute(int durationSeconds, int threads) {
        long deadlineNanos = System.nanoTime() + (long) durationSeconds * 1_000_000_000L;
        CountDownLatch latch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            Thread worker = new Thread(() -> {
                long localChecksum = 0;
                ThreadLocalRandom rng = ThreadLocalRandom.current();
                List<byte[]> retained = new ArrayList<>();

                while (System.nanoTime() < deadlineNanos) {
                    // Allocate a batch of objects with varying sizes
                    for (int i = 0; i < BATCH_SIZE; i++) {
                        int size = rng.nextInt(MIN_SIZE, MAX_SIZE);
                        byte[] data = new byte[size];
                        data[0] = (byte) size;
                        data[size - 1] = (byte) (size >> 8);
                        localChecksum ^= data[0];

                        // Retain every Nth object
                        if (i % RETAIN_EVERY_N == 0) {
                            retained.add(data);
                        }
                    }

                    // Cap retained list to prevent OOM
                    while (retained.size() > MAX_RETAINED) {
                        // Remove random entries to create holes
                        int removeIdx = rng.nextInt(retained.size());
                        byte[] removed = retained.remove(removeIdx);
                        localChecksum ^= removed.length;
                    }

                    // Periodically evict random retained objects to create more fragmentation
                    if (rng.nextInt(10) < 3 && !retained.isEmpty()) {
                        int evictCount = rng.nextInt(1, Math.min(100, retained.size()) + 1);
                        for (int i = 0; i < evictCount && !retained.isEmpty(); i++) {
                            int idx = rng.nextInt(retained.size());
                            byte[] evicted = retained.remove(idx);
                            localChecksum ^= evicted.length;
                        }
                    }
                }

                checksum ^= localChecksum;
                latch.countDown();
            }, "frag-worker-" + t);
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
        return "Fragmentation Stress";
    }

    @Override
    public String getDescription() {
        return "Creates fragmented heap with varying object sizes and selective retention";
    }
}
