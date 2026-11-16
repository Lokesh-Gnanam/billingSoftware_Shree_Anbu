package com.saj.billing.service;

import com.saj.billing.config.StorageProperties;
import com.saj.billing.dto.BackupResponse;
import com.saj.billing.exception.BackupException;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class BackupService {

    private final StorageProperties storageProperties;
    private final DataSource dataSource;

    public BackupService(StorageProperties storageProperties, DataSource dataSource) {
        this.storageProperties = storageProperties;
        this.dataSource = dataSource;
    }

    /**
     * Executes backup across Local computer and external USB drive.
     */
    public BackupResponse performBackup(String optionalUsbPath) {
        BackupResponse response = new BackupResponse();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        File localBackupDir = new File(storageProperties.getBackupsDir(), "local");
        if (!localBackupDir.exists()) {
            localBackupDir.mkdirs();
        }

        File localBackupFile = new File(localBackupDir, "saj_backup_" + timestamp + ".db");
        File localChecksumFile = new File(localBackupDir, "saj_backup_" + timestamp + ".db.sha256");

        try {
            // 1. Create SQLite Online Backup Snapshot using VACUUM INTO
            createDatabaseSnapshot(localBackupFile);

            // 2. Compute SHA-256 Checksum
            String localChecksum = calculateSha256(localBackupFile);
            Files.writeString(localChecksumFile.toPath(), localChecksum);

            // 3. Verify Local Backup Integrity
            boolean localValid = verifyDatabaseIntegrity(localBackupFile, localChecksum);
            if (!localValid) {
                response.setLocalStatus(BackupResponse.BackupStatus.BACKUP_FAILED);
                response.setMessage("Local backup integrity verification failed");
                return response;
            }

            response.setLocalStatus(BackupResponse.BackupStatus.LOCAL_BACKUP_SUCCESSFUL);
            response.setLocalBackupPath(localBackupFile.getAbsolutePath());
            response.setLocalChecksumSha256(localChecksum);
            response.setVerified(true);

            // 4. Incremental Photo Backup to Local
            backupPhotosIncrementally(new File(storageProperties.getBackupsDir(), "photos_backup"));

            // 5. USB Backup handling
            String usbTargetDir = resolveUsbPath(optionalUsbPath);
            if (usbTargetDir == null || usbTargetDir.trim().isEmpty()) {
                response.setUsbStatus(BackupResponse.BackupStatus.USB_UNAVAILABLE);
                response.setMessage("Local backup successful. External USB drive unavailable or not configured.");
            } else {
                File usbDir = new File(usbTargetDir);
                if (!usbDir.exists() || !usbDir.canWrite()) {
                    response.setUsbStatus(BackupResponse.BackupStatus.USB_UNAVAILABLE);
                    response.setMessage("Local backup successful. Configured USB path is not writable: " + usbTargetDir);
                } else {
                    File usbBackupFile = new File(usbDir, "saj_backup_" + timestamp + ".db");
                    File usbChecksumFile = new File(usbDir, "saj_backup_" + timestamp + ".db.sha256");

                    // Copy to USB
                    Files.copy(localBackupFile.toPath(), usbBackupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    // Re-read from USB and calculate checksum to verify physical write
                    String usbReadChecksum = calculateSha256(usbBackupFile);
                    if (!localChecksum.equalsIgnoreCase(usbReadChecksum)) {
                        response.setUsbStatus(BackupResponse.BackupStatus.BACKUP_FAILED);
                        response.setMessage("USB backup checksum mismatch! Potential write corruption on external drive.");
                    } else {
                        // Check DB integrity directly on USB file
                        boolean usbIntegrity = verifyDatabaseIntegrity(usbBackupFile, usbReadChecksum);
                        if (usbIntegrity) {
                            Files.writeString(usbChecksumFile.toPath(), usbReadChecksum);
                            // Backup photos to USB
                            backupPhotosIncrementally(new File(usbDir, "photos_backup"));

                            response.setUsbStatus(BackupResponse.BackupStatus.USB_BACKUP_SUCCESSFUL);
                            response.setUsbBackupPath(usbBackupFile.getAbsolutePath());
                            response.setUsbChecksumSha256(usbReadChecksum);
                            response.setMessage("Both Local and External USB backups created and verified successfully.");
                        } else {
                            response.setUsbStatus(BackupResponse.BackupStatus.BACKUP_FAILED);
                            response.setMessage("USB backup file failed SQLite PRAGMA integrity check.");
                        }
                    }
                }
            }

            // 6. Manage 12 monthly retention rotation
            rotateRetentionSnapshots(localBackupDir);

        } catch (Exception e) {
            response.setLocalStatus(BackupResponse.BackupStatus.BACKUP_FAILED);
            response.setMessage("Backup execution failed: " + e.getMessage());
        }

        return response;
    }

    /**
     * Creates an online snapshot of the SQLite database using VACUUM INTO.
     */
    public void createDatabaseSnapshot(File destinationFile) throws Exception {
        if (destinationFile.exists()) {
            destinationFile.delete();
        }

        // Standard VACUUM INTO creates a transactionally consistent copy
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            String escapedPath = destinationFile.getAbsolutePath().replace("\\", "/");
            stmt.execute("VACUUM INTO '" + escapedPath + "'");
        }
    }

    /**
     * Verifies SQLite database integrity using PRAGMA integrity_check and SHA-256 match.
     */
    public boolean verifyDatabaseIntegrity(File dbFile, String expectedSha256) {
        if (!dbFile.exists() || dbFile.length() == 0) {
            return false;
        }

        try {
            String actualSha256 = calculateSha256(dbFile);
            if (!actualSha256.equalsIgnoreCase(expectedSha256)) {
                return false;
            }

            // Verify with SQLite PRAGMA integrity_check
            String jdbcUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            try (Connection conn = DriverManager.getConnection(jdbcUrl);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA integrity_check;")) {
                if (rs.next()) {
                    String status = rs.getString(1);
                    return "ok".equalsIgnoreCase(status);
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * Calculates SHA-256 hash of a file.
     */
    public static String calculateSha256(File file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream fis = new FileInputStream(file)) {
            byte[] byteArray = new byte[8192];
            int bytesCount;
            while ((bytesCount = fis.read(byteArray)) != -1) {
                digest.update(byteArray, 0, bytesCount);
            }
        }
        byte[] bytes = digest.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void backupPhotosIncrementally(File targetPhotosDir) throws IOException {
        File sourcePhotosDir = new File(storageProperties.getPhotosDir());
        if (!sourcePhotosDir.exists()) return;
        if (!targetPhotosDir.exists()) {
            targetPhotosDir.mkdirs();
        }

        File[] photos = sourcePhotosDir.listFiles();
        if (photos != null) {
            for (File photo : photos) {
                if (photo.isFile()) {
                    File targetFile = new File(targetPhotosDir, photo.getName());
                    if (!targetFile.exists() || targetFile.length() != photo.length() || targetFile.lastModified() < photo.lastModified()) {
                        Files.copy(photo.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        }
    }

    private void rotateRetentionSnapshots(File backupDir) {
        // Enforce 12 monthly copies retention limit
        File[] backups = backupDir.listFiles((dir, name) -> name.endsWith(".db"));
        if (backups != null && backups.length > 12) {
            // Sort by modification time ascending (oldest first)
            java.util.Arrays.sort(backups, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
            int deleteCount = backups.length - 12;
            for (int i = 0; i < deleteCount; i++) {
                backups[i].delete();
                File sha = new File(backups[i].getAbsolutePath() + ".sha256");
                if (sha.exists()) sha.delete();
            }
        }
    }

    /**
     * Detects available removable/USB drives or returns configured path.
     */
    public String resolveUsbPath(String userSuppliedPath) {
        if (userSuppliedPath != null && !userSuppliedPath.trim().isEmpty()) {
            return userSuppliedPath.trim();
        }
        if (storageProperties.getUsbBackupPath() != null && !storageProperties.getUsbBackupPath().trim().isEmpty()) {
            return storageProperties.getUsbBackupPath().trim();
        }

        // Auto-detect candidate USB drives
        List<String> removableDrives = detectRemovableDrives();
        if (!removableDrives.isEmpty()) {
            return removableDrives.get(0) + File.separator + "SreeAnbuJewellers_Backups";
        }

        return null;
    }

    public List<String> detectRemovableDrives() {
        List<String> list = new ArrayList<>();
        File[] roots = File.listRoots();
        if (roots != null) {
            for (File root : roots) {
                String path = root.getAbsolutePath();
                // On Windows, skip C: system drive as USB candidate
                if (!path.toUpperCase().startsWith("C:") && root.canWrite()) {
                    list.add(path);
                }
            }
        }
        return list;
    }
}

