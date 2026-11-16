package com.saj.billing.dto;

public class StorageDashboardResponse {

    private long databaseSizeBytes;
    private long customerPhotosSizeBytes;
    private long generatedPdfsSizeBytes;
    private long backupsSizeBytes;
    private long totalApplicationStorageBytes;
    private long availableDiskSpaceBytes;
    private long totalDiskSpaceBytes;
    private boolean lowDiskSpaceWarning;
    private String warningMessage;

    public StorageDashboardResponse() {}

    public long getDatabaseSizeBytes() { return databaseSizeBytes; }
    public void setDatabaseSizeBytes(long databaseSizeBytes) { this.databaseSizeBytes = databaseSizeBytes; }

    public long getCustomerPhotosSizeBytes() { return customerPhotosSizeBytes; }
    public void setCustomerPhotosSizeBytes(long customerPhotosSizeBytes) { this.customerPhotosSizeBytes = customerPhotosSizeBytes; }

    public long getGeneratedPdfsSizeBytes() { return generatedPdfsSizeBytes; }
    public void setGeneratedPdfsSizeBytes(long generatedPdfsSizeBytes) { this.generatedPdfsSizeBytes = generatedPdfsSizeBytes; }

    public long getBackupsSizeBytes() { return backupsSizeBytes; }
    public void setBackupsSizeBytes(long backupsSizeBytes) { this.backupsSizeBytes = backupsSizeBytes; }

    public long getTotalApplicationStorageBytes() { return totalApplicationStorageBytes; }
    public void setTotalApplicationStorageBytes(long totalApplicationStorageBytes) { this.totalApplicationStorageBytes = totalApplicationStorageBytes; }

    public long getAvailableDiskSpaceBytes() { return availableDiskSpaceBytes; }
    public void setAvailableDiskSpaceBytes(long availableDiskSpaceBytes) { this.availableDiskSpaceBytes = availableDiskSpaceBytes; }

    public long getTotalDiskSpaceBytes() { return totalDiskSpaceBytes; }
    public void setTotalDiskSpaceBytes(long totalDiskSpaceBytes) { this.totalDiskSpaceBytes = totalDiskSpaceBytes; }

    public boolean isLowDiskSpaceWarning() { return lowDiskSpaceWarning; }
    public void setLowDiskSpaceWarning(boolean lowDiskSpaceWarning) { this.lowDiskSpaceWarning = lowDiskSpaceWarning; }

    public String getWarningMessage() { return warningMessage; }
    public void setWarningMessage(String warningMessage) { this.warningMessage = warningMessage; }
}

