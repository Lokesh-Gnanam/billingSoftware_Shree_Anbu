package com.saj.billing;

import com.saj.billing.config.StorageProperties;
import com.saj.billing.dto.BackupResponse;
import com.saj.billing.service.BackupService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteDataSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class BackupServiceTest {

    @TempDir
    Path tempDir;

    private StorageProperties storageProperties;
    private SQLiteDataSource dataSource;
    private BackupService backupService;
    private File testDbFile;

    @BeforeEach
    void setUp() throws Exception {
        storageProperties = new StorageProperties();
        storageProperties.setBaseDir(tempDir.toString());

        testDbFile = new File(tempDir.toFile(), "db/saj_billing.db");
        testDbFile.getParentFile().mkdirs();

        dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + testDbFile.getAbsolutePath());

        // Create sample table and data in test DB
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE test_table (id INTEGER PRIMARY KEY, name TEXT);");
            stmt.execute("INSERT INTO test_table (name) VALUES ('Sample Record');");
        }

        backupService = new BackupService(storageProperties, dataSource);
    }

    @AfterEach
    void tearDown() {
        // Clean up
    }

    @Test
    @DisplayName("Test SHA-256 Checksum calculation and SQLite Backup integrity check")
    void testBackupAndSha256Verification() throws Exception {
        File backupSnapshot = new File(tempDir.toFile(), "snapshot.db");
        backupService.createDatabaseSnapshot(backupSnapshot);

        assertTrue(backupSnapshot.exists());
        assertTrue(backupSnapshot.length() > 0);

        String sha256 = BackupService.calculateSha256(backupSnapshot);
        assertNotNull(sha256);
        assertEquals(64, sha256.length()); // SHA-256 is 64 hex chars

        boolean isValid = backupService.verifyDatabaseIntegrity(backupSnapshot, sha256);
        assertTrue(isValid, "Backup database snapshot must pass PRAGMA integrity_check and SHA-256 verification");
    }

    @Test
    @DisplayName("Test Full Backup Workflow: Local successful and USB detection/simulation")
    void testPerformBackupWorkflow() throws IOException {
        Path simulatedUsbDir = Files.createDirectories(tempDir.resolve("simulated_usb"));

        BackupResponse response = backupService.performBackup(simulatedUsbDir.toString());

        assertNotNull(response);
        assertEquals(BackupResponse.BackupStatus.LOCAL_BACKUP_SUCCESSFUL, response.getLocalStatus());
        assertEquals(BackupResponse.BackupStatus.USB_BACKUP_SUCCESSFUL, response.getUsbStatus());
        assertTrue(response.isVerified());
        assertNotNull(response.getLocalBackupPath());
        assertNotNull(response.getUsbBackupPath());
        assertNotNull(response.getLocalChecksumSha256());
        assertEquals(response.getLocalChecksumSha256(), response.getUsbChecksumSha256());

        // Verify that the files physically exist
        assertTrue(new File(response.getLocalBackupPath()).exists());
        assertTrue(new File(response.getUsbBackupPath()).exists());
        assertTrue(new File(response.getLocalBackupPath() + ".sha256").exists());
        assertTrue(new File(response.getUsbBackupPath() + ".sha256").exists());
    }

    @Test
    @DisplayName("Test USB Unavailable when invalid/missing USB path configured")
    void testUsbUnavailableHandling() {
        BackupResponse response = backupService.performBackup("Z:\\NonExistentUsbMountPoint12345");

        assertNotNull(response);
        assertEquals(BackupResponse.BackupStatus.LOCAL_BACKUP_SUCCESSFUL, response.getLocalStatus());
        assertEquals(BackupResponse.BackupStatus.USB_UNAVAILABLE, response.getUsbStatus());
        assertTrue(response.isVerified());
    }
}

