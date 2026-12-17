package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Учебный каркас: оба метода реализует студент в ЛР 8. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        for (int index = 0; index < inputs.size(); index++) {
            T input = inputs.get(index);
            try {
                R value = function.apply(input);
                results.add(TaskResult.success(index, value));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Sequential processing interrupted", e);
            } catch (Exception e) {
                results.add(TaskResult.failure(index, e));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Future<R>> futures = new ArrayList<>();
        for (T input : inputs) {
            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>();

        try {
            for (int index = 0; index < futures.size(); index++) {
                try {
                    R value = futures.get(index).get();
                    results.add(TaskResult.success(index, value));
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof Exception cause) {
                        results.add(TaskResult.failure(index, cause));
                    } else {
                        throw new IllegalStateException("Task failed", e.getCause());
                    }
                }
            }
        } catch (InterruptedException e) {
            for (Future<R> future : futures) {
                if (!future.isDone()) {
                    future.cancel(true);
                }
            }
            throw e;
        }
        return results;
    }
}
