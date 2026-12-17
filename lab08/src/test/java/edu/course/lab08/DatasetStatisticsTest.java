package edu.course.lab08;

import java.util.List;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatasetStatisticsTest {

    @Test
    void processesIndependentDatasetParts() throws InterruptedException {
        var inputs = List.of(new double[]{1, 2, 3}, new double[]{}, new double[]{-2, 6});
        var processor = new BatchProcessor<double[], DatasetStatistics>();
        var sequential = processor.processSequentially(inputs, DatasetStatistics::calculate);

        var executor = Executors.newFixedThreadPool(2);
        try {
            var concurrent = processor.processConcurrently(inputs, DatasetStatistics::calculate, executor);
            for (var results : List.of(sequential, concurrent)) {
                assertEquals(3, results.size());
                assertEquals(new DatasetStatistics(6, 2), results.get(0).value());
                assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
                assertEquals(new DatasetStatistics(4, 2), results.get(2).value());
            }
            assertArrayEquals(new double[]{1, 2, 3}, inputs.get(0));
            assertArrayEquals(new double[]{-2, 6}, inputs.get(2));
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void rejectsNonFiniteAndMissingValues() {
        assertThrows(IllegalArgumentException.class, () -> DatasetStatistics.calculate(new double[]{Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> DatasetStatistics.calculate(new double[]{Double.POSITIVE_INFINITY}));
        assertThrows(IllegalArgumentException.class, () -> DatasetStatistics.calculate(null));
    }
}
