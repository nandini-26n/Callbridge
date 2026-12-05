package com.callbridge.callbridge_backend.config;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Starts a PostgreSQL server on a free local port for the default profile.
 * Data is kept in {@code app.embedded-postgres.data-dir} so records survive a
 * restart. Activate the {@code prod} profile (or set {@code app.database.mode}
 * to {@code external}) to use a database you manage yourself.
 */
@Configuration
@ConditionalOnProperty(name = "app.database.mode", havingValue = "embedded", matchIfMissing = true)
public class EmbeddedPostgresConfig {

    @Bean(destroyMethod = "close")
    public EmbeddedPostgres embeddedPostgres(
            @Value("${app.embedded-postgres.data-dir:pgdata}") String dataDir
    ) throws IOException {
        Path directory = Path.of(dataDir).toAbsolutePath();
        clearStaleLock(directory);
        Files.createDirectories(directory);
        return EmbeddedPostgres.builder()
                .setDataDirectory(directory)
                .setCleanDataDirectory(false)
                .start();
    }

    /**
     * A hard shutdown can leave {@code postmaster.pid} behind. Remove it when
     * the process it names is no longer running; otherwise PostgreSQL refuses
     * to start against the data directory.
     */
    private static void clearStaleLock(Path dataDir) throws IOException {
        Path pidFile = dataDir.resolve("postmaster.pid");
        if (!Files.exists(pidFile)) {
            return;
        }

        String firstLine = Files.readAllLines(pidFile).stream().findFirst().orElse("").trim();
        try {
            long pid = Long.parseLong(firstLine);
            boolean alive = ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false);
            if (!alive) {
                Files.deleteIfExists(pidFile);
            }
        } catch (NumberFormatException ignored) {
            // Leave an unreadable lock file alone rather than guessing.
        }
    }

    @Bean
    public DataSource dataSource(EmbeddedPostgres embeddedPostgres) throws IOException {
        return embeddedPostgres.getPostgresDatabase();
    }
}
