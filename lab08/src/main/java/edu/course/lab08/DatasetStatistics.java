package edu.course.lab08;

/** Statistics for one independent part of a dataset. */
public record DatasetStatistics(double sum, double average) {

    public static DatasetStatistics calculate(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Dataset part must not be empty");
        }

        double sum = 0;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Dataset values must be finite");
            }
            sum += value;
        }
        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException("Dataset sum is outside the finite range");
        }

        return new DatasetStatistics(sum, sum / values.length);
    }
}
