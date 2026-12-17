package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BatchProcessorTest {

    @Test
    void continuesAfterOneTaskFails() {
        var processor = new BatchProcessor<Integer, Integer>();
        var results = processor.processSequentially(List.of(2, 0, 5), n -> 10 / n);
        assertEquals(3, results.size());

        var first = results.get(0);
        assertEquals(0, first.index());
        assertEquals(5, first.value());

        var second = results.get(1);
        assertEquals(1, second.index());
        assertInstanceOf(ArithmeticException.class, second.error());

        var third = results.get(2);
        assertEquals(2, third.index());
        assertEquals(2, third.value());
    }

    @Test
    void returnsEmptyListForEmptyInput() {
        var processor = new BatchProcessor<Integer, Integer>();
        var results = processor.processSequentially(List.of(), n -> n * 2);
        assertEquals(0, results.size());
    }

    @Test
    void returnsConcurrentResultsInInputOrder() throws InterruptedException {
        var processor = new BatchProcessor<Integer, Integer>();
        var executor = Executors.newFixedThreadPool(2);
        var inputs = new ArrayList<>(List.of(3, 1, 2));
        try {
            var results = processor.processConcurrently(inputs, n -> n * 10, executor);

            assertEquals(List.of(3, 1, 2), inputs);
            assertFalse(executor.isShutdown());
            assertEquals(3, results.size());
            assertEquals(30, results.get(0).value());
            assertEquals(10, results.get(1).value());
            assertEquals(20, results.get(2).value());
            for (int index = 0; index < results.size(); index++) {
                assertEquals(index, results.get(index).index());
                assertTrue(results.get(index).isSuccess());
            }
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void returnsConcurrentResultsWhenOneTaskFails() throws InterruptedException {
        var processor = new BatchProcessor<Integer, Integer>();
        var executor = Executors.newFixedThreadPool(2);
        try {
            var results = processor.processConcurrently(List.of(2, 0, 5), n -> 10 / n, executor);
            assertEquals(3, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals(5, results.get(0).value());
            assertTrue(results.get(0).isSuccess());
            assertEquals(1, results.get(1).index());
            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(ArithmeticException.class, results.get(1).error());
            assertEquals(2, results.get(2).index());
            assertEquals(2, results.get(2).value());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void keepsInputOrderWhenSecondTaskFinishesFirst() throws InterruptedException {
        var processor = new BatchProcessor<Integer, Integer>();
        var secondFinished = new CountDownLatch(1);
        // The first task waits, so the first completed Future must belong to the second task.
        var executor = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
            @Override
            protected void afterExecute(Runnable task, Throwable error) {
                super.afterExecute(task, error);
                secondFinished.countDown();
            }
        };
        try {
            var results = processor.processConcurrently(List.of(1, 2), n -> {
                if (n == 1 && !secondFinished.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Second task did not finish");
                }
                return n * 10;
            }, executor);

            assertEquals(2, results.size());
            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentEmptyInputReturnsEmptyList() throws InterruptedException {
        var processor = new BatchProcessor<Integer, Integer>();
        var executor = Executors.newFixedThreadPool(2);
        try {
            var results = processor.processConcurrently(List.of(), n -> n * 2, executor);
            assertTrue(results.isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void cancelsUnfinishedTasksWhenCollectorIsInterrupted() throws Exception {
        var processor = new BatchProcessor<Integer, Integer>();
        var executor = Executors.newFixedThreadPool(2);
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var workerInterrupted = new CountDownLatch(1);
        var batch = new FutureTask<>(() -> processor.processConcurrently(List.of(1), n -> {
            started.countDown();
            try {
                release.await();
            } catch (InterruptedException e) {
                workerInterrupted.countDown();
                throw e;
            }
            return n;
        }, executor));
        var collector = new Thread(batch);
        collector.start();

        try {
            assertTrue(started.await(5, TimeUnit.SECONDS));
            collector.interrupt();
            var error = assertThrows(ExecutionException.class, () -> batch.get(5, TimeUnit.SECONDS));
            assertInstanceOf(InterruptedException.class, error.getCause());
            assertTrue(workerInterrupted.await(5, TimeUnit.SECONDS));
            assertFalse(executor.isShutdown());
        } finally {
            release.countDown();
            collector.interrupt();
            executor.shutdownNow();
        }
    }
}
