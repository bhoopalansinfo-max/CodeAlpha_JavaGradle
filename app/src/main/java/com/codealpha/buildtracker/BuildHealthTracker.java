package com.codealpha.buildtracker;

import java.util.List;

public final class BuildHealthTracker {

    public enum Status {
        SUCCESS, FAILURE
    }

    public record BuildRecord(
            String buildId,
            Status status,
            long durationSeconds) {

        public BuildRecord {
            if (buildId == null || buildId.isBlank()
                    || status == null || durationSeconds < 0) {
                throw new IllegalArgumentException(
                        "Invalid build record");
            }
        }
    }

    public record BuildReport(
            int totalBuilds,
            long successfulBuilds,
            long failedBuilds,
            double successRate,
            double averageDurationSeconds,
            String healthStatus) {
    }

    public BuildReport analyze(List<BuildRecord> builds) {

        int total = builds.size();

        long successful = builds.stream()
                .filter(build -> build.status() == Status.SUCCESS)
                .count();

        long failed = total - successful;

        double successRate = total == 0
                ? 0 : (successful * 100.0) / total;

        double averageDuration = builds.stream()
                .mapToLong(BuildRecord::durationSeconds)
                .average()
                .orElse(0);

        String healthStatus;

        if (total == 0) {
            healthStatus = "NO DATA";
        } else if (successRate >= 90) {
            healthStatus = "HEALTHY";
        } else if (successRate >= 70) {
            healthStatus = "WARNING";
        } else {
            healthStatus = "CRITICAL";
        }

        return new BuildReport(
                total,
                successful,
                failed,
                round(successRate),
                round(averageDuration),
                healthStatus
        );
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}