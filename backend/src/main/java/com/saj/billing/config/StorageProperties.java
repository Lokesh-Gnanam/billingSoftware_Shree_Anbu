package com.saj.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
@ConfigurationProperties(prefix = "saj.storage")
public class StorageProperties {

    private String baseDir = getDefaultStorageDir();
    private String usbBackupPath = "";
    private long lowDiskSpaceThresholdMb = 2048; // 2GB

    private static String getDefaultStorageDir() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isEmpty()) {
            return appData + File.separator + "SreeAnbuJewellers";
        }
        return System.getProperty("user.home") + File.separator + ".sreeanbu";
    }

    public String getBaseDir() { return baseDir; }
    public void setBaseDir(String baseDir) { this.baseDir = baseDir; }

    public String getUsbBackupPath() { return usbBackupPath; }
    public void setUsbBackupPath(String usbBackupPath) { this.usbBackupPath = usbBackupPath; }

    public long getLowDiskSpaceThresholdMb() { return lowDiskSpaceThresholdMb; }
    public void setLowDiskSpaceThresholdMb(long lowDiskSpaceThresholdMb) { this.lowDiskSpaceThresholdMb = lowDiskSpaceThresholdMb; }

    public String getDatabaseDir() { return baseDir + File.separator + "db"; }
    public String getPhotosDir() { return baseDir + File.separator + "photos"; }
    public String getBillsDir() { return baseDir + File.separator + "bills"; }
    public String getBackupsDir() { return baseDir + File.separator + "backups"; }
    public String getDatabaseFilePath() { return getDatabaseDir() + File.separator + "saj_billing.db"; }
}

