package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.qsetTests;

import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.ConcurrentWriteException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.QSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Concurrency Tests for {@link QSet}. Uses the Integer type.
 */
class QSetConcurrencyTest extends QSetTestBase {
    private static final int LIMIT = 1000000;

    @Tag("heavy")
    @Test
    void testConcurrency() {
        List<Runnable> writeLambdas = getWriteLambdas();
        for (int i = 0; i < writeLambdas.size(); i++) {
            Runnable firstWriter = writeLambdas.get(i);
            for (int j = i; j < writeLambdas.size(); j++) {
                Runnable secondWriter = writeLambdas.get(j);

                System.out.println(i + ":" + j);

                assertTrue(throwsConcurrencyException(firstWriter, secondWriter));
            }
        }
    }

    /**
     * Checks, if 2 methods can throw a concurrency exception
     * @param firstWriter the first method
     * @param secondWriter the second method
     * @return true, if a {@link ConcurrentWriteException} was thrown after a maximum of {@link #LIMIT} tries, false otherwise
     */
    private static boolean throwsConcurrencyException(Runnable firstWriter, Runnable secondWriter) {
        for (int attempt = 0; attempt < LIMIT; attempt++) {
            if (tryConcurrently(firstWriter, secondWriter)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Lets 2 Runnables run in 2 separate Threads.
     * @param firstWriter the first Runnable
     * @param secondWriter the second Runnable
     * @return true, if one has thrown an {@link ConcurrentWriteException}, false otherwise
     */
    private static boolean tryConcurrently(Runnable firstWriter, Runnable secondWriter) {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CountDownLatch start = new CountDownLatch(1);

            Future<?> first = executor.submit(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                firstWriter.run();
            });

            Future<?> second = executor.submit(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                secondWriter.run();
            });

            start.countDown();

            return isConcurrentWriteException(first)
                    || isConcurrentWriteException(second);

        }
    }

    /**
     * Checks, if a thread has thrown a {@link ConcurrentWriteException}
     * @param future the thread to check
     * @return true, if the exception was thrown, false otherwise
     */
    private static boolean isConcurrentWriteException(Future<?> future) {
        try {
            future.get();
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof ConcurrentWriteException) {
                return true;
            }

            throw new RuntimeException(e.getCause());
        }
    }
}
