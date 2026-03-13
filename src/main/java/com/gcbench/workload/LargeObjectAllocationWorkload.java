package com.gcbench.workload;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Allocates large objects (1MB-32MB) that bypass TLAB and go directly
 * to old-gen or humongous regions. Tests GC handling of large objects.
 */
public class LargeObjectAllocationWorkload implements Workload {

    private static final int MIN_SIZE_MB = 1;
    private static final int MAX_SIZE_MB = 32;
    private static final int RETAINED_LIST_MAX = 10;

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
                    int sizeMb = rng.nextInt(MIN_SIZE_MB, MAX_SIZE_MB + 1);
                    byte[] large = new byte[sizeMb * 1024 * 1024];

                    for (int i = 0; i < large.length; i += 4096) {
                        large[i] = (byte) (i & 0xFF);
                    }
                    localChecksum ^= large[0] + large[large.length - 1];

                    if (rng.nextBoolean()) {
                        retained.add(large);
                        if (retained.size() > RETAINED_LIST_MAX) {
                            byte[] removed = retained.remove(0);
                            localChecksum ^= removed.length;
                        }
                    }

                    try {
                        Thread.sleep(rng.nextInt(50, 200));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

                checksum ^= localChecksum;
                latch.countDown();
            }, "largeobj-worker-" + t);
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
        return "Large Object Allocation";
    }

    @Override
    public String getDescription() {
        return "Allocates 1-32MB arrays to stress humongous region handling and large object paths";
    }
}
