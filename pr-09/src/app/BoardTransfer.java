package app;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.util.concurrent.CountDownLatch;

public final class BoardTransfer {
    private static final class Board {
        final int id;
        int tasks;
        Board(int id, int tasks) { this.id = id; this.tasks = tasks; }
    }

    public static void main(String[] args) throws InterruptedException {
        var sprint = new Board(1, 5);
        var backlog = new Board(2, 3);
        boolean ordered = args.length == 1 && args[0].equals("ordered");
        var bothLocked = new CountDownLatch(2);
        var left = worker("sprint-to-backlog", sprint, backlog, ordered, bothLocked);
        var right = worker("backlog-to-sprint", backlog, sprint, ordered, bothLocked);
        left.start();
        right.start();
        if (ordered) {
            left.join();
            right.join();
            System.out.printf("Finished: sprint=%d, backlog=%d, total=%d%n",
                    sprint.tasks, backlog.tasks, sprint.tasks + backlog.tasks);
        } else {
            var bean = ManagementFactory.getThreadMXBean();
            for (int attempt = 0; attempt < 100; attempt++) {
                long[] ids = bean.findMonitorDeadlockedThreads();
                if (ids != null) {
                    System.out.println("Java monitor deadlock detected:");
                    for (ThreadInfo info : bean.getThreadInfo(ids, true, true)) System.out.println(info);
                    return;
                }
                Thread.sleep(20);
            }
            throw new AssertionError("No deadlock detected");
        }
    }

    private static Thread worker(String name, Board from, Board to, boolean ordered, CountDownLatch bothLocked) {
        return Thread.ofPlatform().daemon(!ordered).name(name).unstarted(() -> {
            Board first = ordered && to.id < from.id ? to : from;
            Board second = first == from ? to : from;
            synchronized (first) {
                if (!ordered) {
                    bothLocked.countDown();
                    try {
                        bothLocked.await();
                        Thread.sleep(50);
                    } catch (InterruptedException error) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                synchronized (second) {
                    if (from.tasks > 0) {
                        from.tasks--;
                        to.tasks++;
                    }
                }
            }
        });
    }
}
