package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void filtersByStatusInInputOrder() {
        DataSample firstReady = new DataSample("S-3", "Cat", "A", 8, SampleStatus.READY);
        DataSample raw = new DataSample("S-2", "Dog", "B", 3, SampleStatus.RAW);
        DataSample secondReady = new DataSample("S-1", "Bird", "A", 2, SampleStatus.READY);

        List<DataSample> result = analytics.filterByStatus(
                List.of(firstReady, raw, secondReady), SampleStatus.READY);

        assertEquals(List.of(firstReady, secondReady), result);
    }

    @Test
    void returnsEmptyListWhenNoStatusMatches() {
        DataSample raw = new DataSample("S-1", "Cat", "A", 2, SampleStatus.RAW);

        assertEquals(List.of(), analytics.filterByStatus(List.of(raw), SampleStatus.PROCESSED));
    }

    @Test
    void normalizesAndSortsLabelsKeepingDuplicates() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "  Zebra ", "A", 2, SampleStatus.RAW),
                new DataSample("S-2", "CAT", "A", 3, SampleStatus.READY),
                new DataSample("S-3", "cat", "B", 8, SampleStatus.PROCESSED));

        assertEquals(List.of("cat", "cat", "zebra"), analytics.sortedNormalizedLabels(samples));
        assertEquals("  Zebra ", samples.getFirst().getLabel());
    }

    @Test
    void countsSamplesBySource() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "Cat", "A", 2, SampleStatus.RAW),
                new DataSample("S-2", "Dog", "B", 8, SampleStatus.READY),
                new DataSample("S-3", "Bird", "A", 3, SampleStatus.PROCESSED));

        assertEquals(Map.of("A", 2L, "B", 1L), analytics.countBySource(samples));
    }

    @Test
    void findsSampleWithGreatestFeatureCount() {
        DataSample smaller = new DataSample("S-1", "Cat", "A", 2, SampleStatus.RAW);
        DataSample larger = new DataSample("S-2", "Dog", "B", 8, SampleStatus.READY);
        DataSample middle = new DataSample("S-3", "Bird", "A", 3, SampleStatus.PROCESSED);

        assertEquals(Optional.of(larger), analytics.maxByFeatureCount(List.of(smaller, larger, middle)));
    }

    @Test
    void handlesSingleSample() {
        DataSample sample = new DataSample("S-1", " CAT ", "A", 2, SampleStatus.RAW);
        List<DataSample> samples = List.of(sample);

        assertEquals(List.of(sample), analytics.filterByStatus(samples, SampleStatus.RAW));
        assertEquals(List.of("cat"), analytics.sortedNormalizedLabels(samples));
        assertEquals(Map.of("A", 1L), analytics.countBySource(samples));
        assertEquals(Optional.of(sample), analytics.maxByFeatureCount(samples));
        assertEquals(List.of(sample), analytics.sortedByFeatureCountAndId(samples));
    }

    @Test
    void breaksFeatureCountTiesByIdWithoutChangingInput() {
        DataSample larger = new DataSample("S-1", "Cat", "A", 8, SampleStatus.RAW);
        DataSample laterId = new DataSample("S-3", "Dog", "B", 2, SampleStatus.READY);
        DataSample earlierId = new DataSample("S-2", "Bird", "A", 2, SampleStatus.PROCESSED);
        List<DataSample> samples = new ArrayList<>(List.of(larger, laterId, earlierId));
        List<DataSample> original = new ArrayList<>(samples);

        List<DataSample> sorted = analytics.sortedByFeatureCountAndId(samples);

        assertEquals(List.of(earlierId, laterId, larger), sorted);
        assertNotSame(samples, sorted);
        assertEquals(original, samples);
    }

    @Test
    void returnsEmptyResultsForEmptyInput() {
        List<DataSample> samples = List.of();

        assertEquals(List.of(), analytics.filterByStatus(samples, SampleStatus.RAW));
        assertEquals(List.of(), analytics.sortedNormalizedLabels(samples));
        assertEquals(Map.of(), analytics.countBySource(samples));
        assertEquals(Optional.empty(), analytics.maxByFeatureCount(samples));
        assertEquals(List.of(), analytics.sortedByFeatureCountAndId(samples));
    }

    @Test
    void averagesFeatureCountsBySource() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "Cat", "A", 2, SampleStatus.RAW),
                new DataSample("S-2", "Dog", "B", 8, SampleStatus.READY),
                new DataSample("S-3", "Bird", "A", 3, SampleStatus.PROCESSED));

        assertEquals(Map.of("A", 2.5, "B", 8.0), analytics.averageFeatureCountBySource(samples));
    }

    @Test
    void returnsEmptyAverageMapForEmptyInput() {
        assertEquals(Map.of(), analytics.averageFeatureCountBySource(List.of()));
    }
}
