package com.codealpha.buildtracker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class App {

    public static void main(String[] args) {

        if (args.length != 2) {
            System.err.println(
                    "Usage: java -jar app.jar <input.csv> <report.json>");
            System.exit(1);
            return;
        }

        try {
            Path input = Path.of(args[0]).toAbsolutePath().normalize();
            Path output = Path.of(args[1]).toAbsolutePath().normalize();

            if (input.equals(output)) {
                throw new IllegalArgumentException(
                        "Input and output must be different files.");
            }

            var builds = readBuilds(input);
            var report = new BuildHealthTracker().analyze(builds);

            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

            Files.createDirectories(output.getParent());

            Files.writeString(
                    output,
                    gson.toJson(report) + System.lineSeparator(),
                    StandardCharsets.UTF_8
            );

            System.out.println("==================================");
            System.out.println(" CODEALPHA | DEVOPS BUILD TRACKER");
            System.out.println("==================================");
            System.out.println("Application Version : 1.0.0");
            System.out.println("Total Builds        : " + report.totalBuilds());
            System.out.println("Successful Builds   : " + report.successfulBuilds());
            System.out.println("Failed Builds       : " + report.failedBuilds());
            System.out.println("Success Rate        : " + report.successRate() + "%");
            System.out.println("Average Duration    : " + report.averageDurationSeconds() + "s");
            System.out.println("Pipeline Health     : " + report.healthStatus());
            System.out.println("----------------------------------");
            System.out.println("JSON report: " + output);
            System.out.println("==================================");

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    static List<BuildHealthTracker.BuildRecord> readBuilds(
            Path input) throws IOException {

        List<String> lines = Files.readAllLines(
                input, StandardCharsets.UTF_8);

        if (lines.isEmpty() ||
                !lines.get(0).replace("\uFEFF", "").trim()
                        .equalsIgnoreCase("build_id,status,duration_seconds")) {
            throw new IllegalArgumentException("Invalid CSV header.");
        }

        List<BuildHealthTracker.BuildRecord> builds = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) {
                continue;
            }

            String[] columns = lines.get(i).split(",", -1);

            if (columns.length != 3) {
                throw new IllegalArgumentException(
                        "Invalid CSV row at line " + (i + 1));
            }

            try {
                String id = columns[0].trim();

                var status = BuildHealthTracker.Status.valueOf(
                        columns[1].trim().toUpperCase(Locale.ROOT));

                long duration = Long.parseLong(columns[2].trim());

                if (!ids.add(id)) {
                    throw new IllegalArgumentException("Duplicate build ID");
                }

                builds.add(new BuildHealthTracker.BuildRecord(
                        id, status, duration));

            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Invalid build record at line " + (i + 1), e);
            }
        }

        return builds;
    }
}