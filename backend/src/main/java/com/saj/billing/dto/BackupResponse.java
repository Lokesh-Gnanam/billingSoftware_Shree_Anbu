package com.saj.billing.dto;

import java.time.LocalDateTime;

public class BackupResponse {

    public enum BackupStatus {
        LOCAL_BACKUP_SUCCESSFUL,
        USB_BACKUP_SUCCESSFUL,
        USB_UNAVAILABLE,
        BACKUP_FAILED
    }

    private BackupStatus localStatus;
    private BackupStatus usbStatus;
    private String localBackupPath;
    private String usbBackupPath;
    private String localChecksumSha256;
    private String usbChecksumSha256;
    private boolean verified;
    private String message;
    private LocalDateTime timestamp;

    public BackupResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public BackupStatus getLocalStatus() { return localStatus; }
    public void setLocalStatus(BackupStatus localStatus) { this.localStatus = localStatus; }

    public BackupStatus getUsbStatus() { return usbStatus; }
    public void setUsbStatus(BackupStatus usbStatus) { this.usbStatus = usbStatus; }

    public String getLocalBackupPath() { return localBackupPath; }
    public void setLocalBackupPath(String localBackupPath) { this.localBackupPath = localBackupPath; }

    public String getUsbBackupPath() { return usbBackupPath; }
    public void setUsbBackupPath(String usbBackupPath) { this.usbBackupPath = usbBackupPath; }

    public String getLocalChecksumSha256() { return localChecksumSha256; }
    public void setLocalChecksumSha256(String localChecksumSha256) { this.localChecksumSha256 = localChecksumSha256; }

    public String getUsbChecksumSha256() { return usbChecksumSha256; }
    public void setUsbChecksumSha256(String usbChecksumSha256) { this.usbChecksumSha256 = usbChecksumSha256; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

