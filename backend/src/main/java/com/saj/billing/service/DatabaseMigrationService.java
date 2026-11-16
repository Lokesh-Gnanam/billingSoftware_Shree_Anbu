package com.saj.billing.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DatabaseMigrationService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigrationService.class);

    private final DataSource dataSource;

    public DatabaseMigrationService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void runMigrations() {
        log.info("Starting database migration process...");
        try (Connection conn = dataSource.getConnection()) {
            // 1. Create schema_version table if not exists
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS schema_version (
                        version VARCHAR(50) PRIMARY KEY,
                        description VARCHAR(200) NOT NULL,
                        applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        success INTEGER NOT NULL
                    )
                """);
            }

            // 2. Discover migration files
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:db/migration/*.sql");

            Arrays.sort(resources, Comparator.comparing(Resource::getFilename));

            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename == null || !filename.endsWith(".sql")) continue;

                String version = filename.split("__")[0];
                String description = filename.substring(filename.indexOf("__") + 2).replace(".sql", "").replace("_", " ");

                if (isMigrationApplied(conn, version)) {
                    log.info("Migration {} ({}) is already applied. Skipping.", version, description);
                    continue;
                }

                log.info("Applying database migration {} ({})...", version, description);
                applyMigration(conn, resource, version, description);
            }

            log.info("Database migrations completed successfully.");
        } catch (Exception e) {
            log.error("Database migration failed: {}", e.getMessage(), e);
            throw new RuntimeException("Migration failed: " + e.getMessage(), e);
        }
    }

    private boolean isMigrationApplied(Connection conn, String version) throws SQLException {
        String sql = "SELECT COUNT(*) FROM schema_version WHERE version = ? AND success = 1";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, version);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private void applyMigration(Connection conn, Resource resource, String version, String description) throws Exception {
        boolean originalAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            String script;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                script = reader.lines().collect(Collectors.joining("\n"));
            }

            List<String> statements = parseSqlStatements(script);
            try (Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    log.debug("Executing SQL: {}", sql);
                    stmt.execute(sql);
                }
            }

            // Record success
            String insertSql = "INSERT INTO schema_version (version, description, success) VALUES (?, ?, 1)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, version);
                pstmt.setString(2, description);
                pstmt.executeUpdate();
            }

            conn.commit();
            log.info("Migration {} applied successfully.", version);
        } catch (Exception e) {
            conn.rollback();
            log.error("Error executing migration {}: {}", version, e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }
    }

    private List<String> parseSqlStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                continue;
            }
            sb.append(line).append(" ");
            if (trimmed.endsWith(";")) {
                String stmt = sb.toString().trim();
                if (stmt.endsWith(";")) {
                    stmt = stmt.substring(0, stmt.length() - 1).trim();
                }
                if (!stmt.isEmpty()) {
                    statements.add(stmt);
                }
                sb.setLength(0);
            }
        }
        String rem = sb.toString().trim();
        if (!rem.isEmpty()) {
            if (rem.endsWith(";")) {
                rem = rem.substring(0, rem.length() - 1).trim();
            }
            if (!rem.isEmpty()) {
                statements.add(rem);
            }
        }
        return statements;
    }
}
