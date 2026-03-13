package com.gcbench.workload;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Combines short-lived allocation bursts with a persistent LRU cache
 * and periodic large batch allocations. Simulates a realistic server workload.
 */
public class MixedWorkload implements Workload {

    private static final int CACHE_MAX_SIZE = 10_000;
    private volatile long checksum;

    @Override
    public void execute(int durationSeconds, int threads) {
        long deadlineNanos = System.nanoTime() + (long) durationSeconds * 1_000_000_000L;

        // Shared LRU cache (synchronized access via Collections.synchronizedMap)
        Map<Long, byte[]> cache = java.util.Collections.synchronizedMap(
                new LinkedHashMap<>(CACHE_MAX_SIZE, 0.75f, true) {
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<Long, byte[]> eldest) {
                        return size() > CACHE_MAX_SIZE;
                    }
                });

        AtomicLong keyCounter = new AtomicLong();
        int requestThreads = Math.max(1, threads / 2);
        int cacheThreads = Math.max(1, threads / 4);
        int batchThreads = Math.max(1, threads - requestThreads - cacheThreads);

        CountDownLatch latch = new CountDownLatch(requestThreads + cacheThreads + batchThreads);

        // Request simulation threads: short-lived allocations
        for (int t = 0; t < requestThreads; t++) {
            Thread worker = new Thread(() -> {
                long localChecksum = 0;
                ThreadLocalRandom rng = ThreadLocalRandom.current();

                while (System.nanoTime() < deadlineNanos) {
                    // Simulate request/response cycle
                    byte[] request = new byte[rng.nextInt(256, 2048)];
                    rng.nextBytes(request);
                    byte[] response = new byte[rng.nextInt(512, 4096)];
                    rng.nextBytes(response);
                    localChecksum ^= request[0] ^ response[0];

                    // Simulate some processing
                    String[] headers = new String[rng.nextInt(5, 15)];
                    for (int i = 0; i < headers.length; i++) {
                        headers[i] = "header-" + rng.nextInt(1000);
                    }
                    localChecksum ^= headers.length;
                }

                checksum ^= localChecksum;
                latch.countDown();
            }, "request-worker-" + t);
            worker.setDaemon(true);
            worker.start();
        }

        // Cache management threads
        for (int t = 0; t < cacheThreads; t++) {
            Thread worker = new Thread(() -> {
                long localChecksum = 0;
                ThreadLocalRandom rng = ThreadLocalRandom.current();

                while (System.nanoTime() < deadlineNanos) {
                    // Cache put
                    long key = keyCounter.incrementAndGet();
                    byte[] value = new byte[rng.nextInt(1024, 5120)]; // 1-5 KB cache entries
                    rng.nextBytes(value);
                    cache.put(key % (CACHE_MAX_SIZE * 2), value);

                    // Cache read
                    long readKey = rng.nextLong(Math.max(1, keyCounter.get()));
                    byte[] cached = cache.get(readKey % (CACHE_MAX_SIZE * 2));
                    if (cached != null) {
                        localChecksum ^= cached[0];
                    }
                }

                checksum ^= localChecksum;
                latch.countDown();
            }, "cache-worker-" + t);
            worker.setDaemon(true);
            worker.start();
        }

        // Batch processing threads: periodic large allocations
        for (int t = 0; t < batchThreads; t++) {
            Thread worker = new Thread(() -> {
                long localChecksum = 0;
                ThreadLocalRandom rng = ThreadLocalRandom.current();

                while (System.nanoTime() < deadlineNanos) {
                    // Allocate a large temporary buffer (10-50 MB)
                    int sizeMb = rng.nextInt(10, 50);
                    byte[] batch = new byte[sizeMb * 1024 * 1024];
                    // Simulate processing
                    for (int i = 0; i < batch.length; i += 4096) {
                        batch[i] = (byte) (i & 0xFF);
                    }
                    localChecksum ^= batch[0];

                    // Sleep briefly between batches
                    try {
                        Thread.sleep(rng.nextInt(3000, 5000));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

                checksum ^= localChecksum;
                latch.countDown();
            }, "batch-worker-" + t);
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
        return "Mixed Workload";
    }

    @Override
    public String getDescription() {
        return "Combines short-lived allocations, LRU cache, and periodic large batch processing";
    }
}
