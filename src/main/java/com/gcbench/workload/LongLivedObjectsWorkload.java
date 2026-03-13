package com.gcbench.workload;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds a large in-memory data structure (~200MB) that survives many GC cycles,
 * then continuously mutates entries to create old-generation pressure.
 */
public class LongLivedObjectsWorkload implements Workload {

    private static final int ENTRY_COUNT = 100_000;
    private static final int MIN_VALUE_SIZE = 1024;   // 1 KB
    private static final int MAX_VALUE_SIZE = 4096;   // 4 KB

    private volatile long checksum;

    @Override
    public void execute(int durationSeconds, int threads) {
        // Phase 1: Build up the long-lived data structure
        ConcurrentHashMap<Long, byte[]> dataStore = new ConcurrentHashMap<>(ENTRY_COUNT);

        // Populate the map (single-threaded to avoid measurement noise)
        for (long i = 0; i < ENTRY_COUNT; i++) {
            int size = ThreadLocalRandom.current().nextInt(MIN_VALUE_SIZE, MAX_VALUE_SIZE);
            byte[] value = new byte[size];
            ThreadLocalRandom.current().nextBytes(value);
            dataStore.put(i, value);
        }

        // Phase 2: Continuously mutate entries using multiple threads
        long deadlineNanos = System.nanoTime() + (long) durationSeconds * 1_000_000_000L;
        CountDownLatch latch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            Thread worker = new Thread(() -> {
                long localChecksum = 0;
                ThreadLocalRandom rng = ThreadLocalRandom.current();

                while (System.nanoTime() < deadlineNanos) {
                    // Replace a random entry (creates garbage from old value)
                    long key = rng.nextLong(ENTRY_COUNT);
                    int size = rng.nextInt(MIN_VALUE_SIZE, MAX_VALUE_SIZE);
                    byte[] newValue = new byte[size];
                    rng.nextBytes(newValue);

                    byte[] oldValue = dataStore.put(key, newValue);
                    if (oldValue != null) {
                        localChecksum ^= oldValue[0];
                    }

                    // Occasionally read entries (simulate cache hits)
                    if (rng.nextInt(10) < 3) {
                        long readKey = rng.nextLong(ENTRY_COUNT);
                        byte[] readValue = dataStore.get(readKey);
                        if (readValue != null) {
                            localChecksum ^= readValue[0];
                        }
                    }
                }

                checksum ^= localChecksum;
                latch.countDown();
            }, "longlived-worker-" + t);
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
        return "Long-Lived Objects";
    }

    @Override
    public String getDescription() {
        return "Builds large in-memory data structures that survive many GC cycles with continuous mutation";
    }
}
