package org.oscim.utils;

import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PausableThreadTest {

    private static class Worker extends PausableThread {
        final boolean interruptible, work;
        final CountDownLatch started = new CountDownLatch(1);
        final CountDownLatch finish = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(1);
        volatile boolean interrupted;

        Worker(boolean interruptible, boolean work) {
            this.interruptible = interruptible;
            this.work = work;
        }

        @Override
        protected void doWork() {
            started.countDown();
            try {
                finish.await();
            } catch (InterruptedException e) {
                interrupted = true;
            }
            done.countDown();
        }

        @Override
        protected String getThreadName() {
            return "Worker";
        }

        @Override
        protected boolean hasWork() {
            return work && done.getCount() > 0;
        }

        @Override
        protected boolean isInterruptible() {
            return interruptible;
        }
    }

    private static void pauseWhileWorking(boolean interruptible) throws InterruptedException {
        Worker worker = new Worker(interruptible, true);
        worker.start();
        assertTrue(worker.started.await(5, TimeUnit.SECONDS));
        worker.pause();
        if (!interruptible)
            worker.finish.countDown();
        assertTrue(worker.done.await(5, TimeUnit.SECONDS));
        worker.awaitPausing();
        assertEquals(interruptible, worker.interrupted);
        worker.finish();
    }

    @Test(timeout = 10000)
    public void pauseInterruptsWork() throws InterruptedException {
        pauseWhileWorking(true);
    }

    @Test(timeout = 10000)
    public void pauseWaitsForWorkThatIsNotInterruptible() throws InterruptedException {
        pauseWhileWorking(false);
    }

    @Test(timeout = 10000)
    public void pauseWakesUpThreadWithoutWork() throws InterruptedException {
        Worker worker = new Worker(false, false);
        worker.start();
        // pausing at first, until it waits for work
        while (worker.isPausing() && worker.getState() != Thread.State.WAITING)
            Thread.sleep(1);
        worker.pause();
        worker.awaitPausing();
        worker.finish();
        worker.join();
    }
}
