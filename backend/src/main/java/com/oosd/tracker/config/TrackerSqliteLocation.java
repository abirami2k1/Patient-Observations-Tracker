package com.oosd.tracker.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Resolves {@code ./data/tracker.db} relative to the {@code backend} Maven module directory, not the
 * JVM working directory, so the same database file is used when running from the repo root, from
 * {@code backend}, or from an IDE with an arbitrary working directory.
 */
public final class TrackerSqliteLocation {

    private TrackerSqliteLocation() {
    }

    public static void applyResolvedSqliteUrl(ConfigurableEnvironment environment) {
        String configured = environment.getProperty("spring.datasource.url", "");
        if (!configured.contains("sqlite")) {
            return;
        }
        Path databaseFile = resolvedDatabaseFile();
        try {
            Files.createDirectories(databaseFile.getParent());
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot create SQLite data directory", exception);
        }
        String jdbcUrl = "jdbc:sqlite:" + databaseFile.toAbsolutePath();
        environment.getPropertySources()
                .addFirst(new MapPropertySource("trackerResolvedSqliteUrl", Collections.singletonMap("spring.datasource.url", jdbcUrl)));
    }

    /**
     * Prefer {@code backend/} when the process cwd is the repo root; otherwise treat cwd as the backend module.
     */
    public static Path resolvedDatabaseFile() {
        return backendModuleRoot().resolve("data").resolve("tracker.db");
    }

    public static Path backendModuleRoot() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        if (Files.isRegularFile(cwd.resolve("pom.xml")) && Files.isDirectory(cwd.resolve("src/main/java"))) {
            return cwd;
        }
        Path backend = cwd.resolve("backend");
        if (Files.isRegularFile(backend.resolve("pom.xml"))) {
            return backend.normalize();
        }
        return cwd;
    }
}
