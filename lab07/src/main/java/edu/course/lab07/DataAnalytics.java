package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {
    private static final Comparator<DataSample> BY_FEATURE_COUNT =
            Comparator.comparingInt(DataSample::getFeatureCount);

    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> sortedNormalizedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(sample -> sample.getLabel().strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource, Collectors.counting()));
    }

    public Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return samples.stream().max(BY_FEATURE_COUNT);
    }

    public List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        return samples.stream()
                .sorted(BY_FEATURE_COUNT.thenComparing(DataSample::getId))
                .toList();
    }

    public Map<String, Double> averageFeatureCountBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::getSource,
                        Collectors.averagingInt(DataSample::getFeatureCount)));
    }
}
