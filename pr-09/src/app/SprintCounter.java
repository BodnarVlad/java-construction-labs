package app;

import java.util.concurrent.CountDownLatch;

public final class SprintCounter {
    private static final int THREADS = 16;
    private static final int INCREMENTS = 25_000;
    private int closed;

    private void closeTask() { closed++; }
    private synchronized void closeTaskSafely() { closed++; }

    public static void main(String[] args) throws InterruptedException {
        boolean synchronizedMode = args.length == 1 && args[0].equals("synchronized");
        var counter = new SprintCounter();
        var starting = new CountDownLatch(1);
        var workers = new Thread[THREADS];
        for (int i = 0; i < THREADS; i++) {
            workers[i] = Thread.ofPlatform().unstarted(() -> {
                try {
                    starting.await();
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    return;
                }
                for (int n = 0; n < INCREMENTS; n++) {
                    if (synchronizedMode) counter.closeTaskSafely();
                    else counter.closeTask();
                }
            });
            workers[i].start();
        }
        starting.countDown();
        for (Thread worker : workers) worker.join();
        System.out.printf("%s: %d / %d%n", synchronizedMode ? "synchronized" : "plain",
                counter.closed, THREADS * INCREMENTS);
    }
}
