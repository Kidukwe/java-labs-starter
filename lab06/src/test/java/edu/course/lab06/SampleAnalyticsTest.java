package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleAnalyticsTest {
    private final SampleAnalytics analytics = new SampleAnalytics();

    @Test
    void countsSamplesByStatus() {
        List<DataSample> samples = List.of(
                new DataSample("S-101", "camera-1", 128, SampleStatus.READY),
                new DataSample("S-102", "camera-2", 64, SampleStatus.RAW),
                new DataSample("S-103", "camera-1", 32, SampleStatus.READY));

        Map<SampleStatus, Integer> counts = analytics.countByStatus(samples);

        assertEquals(Map.of(SampleStatus.RAW, 1, SampleStatus.READY, 2), counts);
        assertEquals(List.of(SampleStatus.RAW, SampleStatus.READY), new ArrayList<>(counts.keySet()));
    }

    @Test
    void collectsUniqueSourcesInFirstEncounterOrder() {
        List<DataSample> samples = List.of(
                new DataSample("S-101", "camera-2", 128, SampleStatus.READY),
                new DataSample("S-102", "camera-1", 64, SampleStatus.RAW),
                new DataSample("S-103", "camera-2", 32, SampleStatus.PROCESSED));

        Set<String> sources = analytics.uniqueSources(samples);

        assertEquals(List.of("camera-2", "camera-1"), new ArrayList<>(sources));
    }

    @Test
    void sortsCopyByFeatureCountAndBreaksTiesById() {
        DataSample larger = new DataSample("S-001", "camera-1", Integer.MAX_VALUE, SampleStatus.READY);
        DataSample laterId = new DataSample("S-103", "camera-2", 32, SampleStatus.RAW);
        DataSample earlierId = new DataSample("S-102", "camera-1", 32, SampleStatus.PROCESSED);
        List<DataSample> originalOrder = List.of(larger, laterId, earlierId);
        List<DataSample> samples = new ArrayList<>(originalOrder);

        List<DataSample> sorted = analytics.sortedByFeatureCountAndId(samples);

        assertNotSame(samples, sorted);
        assertEquals(List.of(earlierId, laterId, larger), sorted);
        assertEquals(originalOrder, samples);
    }

    @Test
    void returnsEmptyResultsForEmptyInput() {
        List<DataSample> samples = List.of();

        assertTrue(analytics.countByStatus(samples).isEmpty());
        assertTrue(analytics.uniqueSources(samples).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(samples).isEmpty());
    }
}
