package com.codealpha.buildtracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    private final BuildHealthTracker tracker = new BuildHealthTracker();

    @TempDir
    Path tempDir;

    @Test
    void calculatesBuildStatistics() {

        var builds = List.of(
                new BuildHealthTracker.BuildRecord(
                        "B001", BuildHealthTracker.Status.SUCCESS, 40),
                new BuildHealthTracker.BuildRecord(
                        "B002", BuildHealthTracker.Status.SUCCESS, 60),
                new BuildHealthTracker.BuildRecord(
                        "B003", BuildHealthTracker.Status.FAILURE, 50)
        );

        var report = tracker.analyze(builds);

        assertEquals(3, report.totalBuilds());
        assertEquals(2, report.successfulBuilds());
        assertEquals(1, report.failedBuilds());
        assertEquals(66.67, report.successRate(), 0.01);
        assertEquals(50.0, report.averageDurationSeconds());
    }

    @Test
    void detectsHealthyPipeline() {

        var report = tracker.analyze(List.of(
                new BuildHealthTracker.BuildRecord(
                        "B001", BuildHealthTracker.Status.SUCCESS, 30)
        ));

        assertEquals("HEALTHY", report.healthStatus());
    }

    @Test
    void detectsFailedPipeline() {

        var report = tracker.analyze(List.of(
                new BuildHealthTracker.BuildRecord(
                        "B001", BuildHealthTracker.Status.FAILURE, 30)
        ));

        assertEquals("CRITICAL", report.healthStatus());
    }

    @Test
    void detectsWarningPipeline() {

        var builds = List.of(
                new BuildHealthTracker.BuildRecord(
                        "B001", BuildHealthTracker.Status.SUCCESS, 10),
                new BuildHealthTracker.BuildRecord(
                        "B002", BuildHealthTracker.Status.SUCCESS, 10),
                new BuildHealthTracker.BuildRecord(
                        "B003", BuildHealthTracker.Status.SUCCESS, 10),
                new BuildHealthTracker.BuildRecord(
                        "B004", BuildHealthTracker.Status.FAILURE, 10)
        );

        assertEquals("WARNING", tracker.analyze(builds).healthStatus());
    }

    @Test
    void handlesEmptyBuildHistory() {

        var report = tracker.analyze(List.of());

        assertEquals(0, report.totalBuilds());
        assertEquals("NO DATA", report.healthStatus());
    }

    @Test
    void rejectsNegativeDuration() {

        assertThrows(IllegalArgumentException.class, () ->
                new BuildHealthTracker.BuildRecord(
                        "B001", BuildHealthTracker.Status.SUCCESS, -10));
    }

    @Test
    void readsValidCsv() throws Exception {

        Path csv = tempDir.resolve("builds.csv");

        Files.writeString(csv,
                "build_id,status,duration_seconds\n" +
                "B001,SUCCESS,40\n" +
                "B002,FAILURE,60\n");

        assertEquals(2, App.readBuilds(csv).size());
    }

    @Test
    void rejectsDuplicateBuildIds() throws Exception {

        Path csv = tempDir.resolve("duplicates.csv");

        Files.writeString(csv,
                "build_id,status,duration_seconds\n" +
                "B001,SUCCESS,40\n" +
                "B001,FAILURE,60\n");

        assertThrows(IllegalArgumentException.class,
                () -> App.readBuilds(csv));
    }

    @Test
    void rejectsInvalidStatus() throws Exception {

        Path csv = tempDir.resolve("invalid.csv");

        Files.writeString(csv,
                "build_id,status,duration_seconds\n" +
                "B001,UNKNOWN,40\n");

        assertThrows(IllegalArgumentException.class,
                () -> App.readBuilds(csv));
    }
}