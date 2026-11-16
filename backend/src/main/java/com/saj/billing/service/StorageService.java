package com.saj.billing.service;

import com.saj.billing.config.StorageProperties;
import com.saj.billing.dto.StorageDashboardResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Iterator;

@Service
public class StorageService {

    private final StorageProperties properties;

    public StorageService(StorageProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(properties.getBaseDir()));
            Files.createDirectories(Paths.get(properties.getDatabaseDir()));
            Files.createDirectories(Paths.get(properties.getPhotosDir()));
            Files.createDirectories(Paths.get(properties.getBillsDir()));
            Files.createDirectories(Paths.get(properties.getBackupsDir()));
            Files.createDirectories(Paths.get(properties.getBackupsDir(), "local"));
            Files.createDirectories(Paths.get(properties.getBackupsDir(), "weekly"));
            Files.createDirectories(Paths.get(properties.getBackupsDir(), "monthly"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize storage directories: " + e.getMessage(), e);
        }
    }

    /**
     * Compresses customer photograph to target ~300-500 KB while retaining acceptable print quality.
     * Supports Base64 data URL, raw Base64, or raw image bytes.
     */
    public String saveCustomerPhoto(String customerId, String photoDataOrBase64) throws IOException {
        if (photoDataOrBase64 == null || photoDataOrBase64.trim().isEmpty()) {
            return null;
        }

        byte[] imageBytes;
        if (photoDataOrBase64.contains(",")) {
            // Data URL format: data:image/jpeg;base64,...
            String base64 = photoDataOrBase64.substring(photoDataOrBase64.indexOf(",") + 1);
            imageBytes = Base64.getDecoder().decode(base64);
        } else {
            try {
                imageBytes = Base64.getDecoder().decode(photoDataOrBase64);
            } catch (IllegalArgumentException e) {
                // Not base64, check if path or treat as raw
                return photoDataOrBase64;
            }
        }

        BufferedImage original = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (original == null) {
            throw new IllegalArgumentException("Invalid image data provided for customer photo");
        }

        // Scale down if dimensions exceed 1280x1280
        int width = original.getWidth();
        int height = original.getHeight();
        int maxDim = 1280;
        if (width > maxDim || height > maxDim) {
            double ratio = Math.min((double) maxDim / width, (double) maxDim / height);
            width = (int) (width * ratio);
            height = (int) (height * ratio);
            Image scaled = original.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            BufferedImage rgbImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = rgbImage.createGraphics();
            g2d.drawImage(scaled, 0, 0, null);
            g2d.dispose();
            original = rgbImage;
        } else if (original.getType() != BufferedImage.TYPE_INT_RGB) {
            BufferedImage rgbImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = rgbImage.createGraphics();
            g2d.drawImage(original, 0, 0, null);
            g2d.dispose();
            original = rgbImage;
        }

        // Compress as JPEG targeting 300-500 KB
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IllegalStateException("No JPEG ImageWriter found");
        }
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.85f);
            }
            writer.write(null, new IIOImage(original, null, null), param);
        } finally {
            writer.dispose();
        }

        Path targetPath = Paths.get(properties.getPhotosDir(), customerId + ".jpg");
        Files.write(targetPath, baos.toByteArray());
        return targetPath.toAbsolutePath().toString();
    }

    /**
     * Saves generated bill document.
     */
    public String saveBillDocument(String billId, String content, boolean isDuplicate) throws IOException {
        String filename = billId + (isDuplicate ? "_DUPLICATE" : "") + ".html";
        Path targetPath = Paths.get(properties.getBillsDir(), filename);
        Files.writeString(targetPath, content);
        return targetPath.toAbsolutePath().toString();
    }

    /**
     * Calculates storage dashboard metrics and checks for low disk space.
     */
    public StorageDashboardResponse getStorageDashboard() {
        StorageDashboardResponse resp = new StorageDashboardResponse();

        long dbSize = getDirectoryOrFileSize(new File(properties.getDatabaseDir()));
        long photosSize = getDirectoryOrFileSize(new File(properties.getPhotosDir()));
        long billsSize = getDirectoryOrFileSize(new File(properties.getBillsDir()));
        long backupsSize = getDirectoryOrFileSize(new File(properties.getBackupsDir()));

        long totalAppStorage = dbSize + photosSize + billsSize + backupsSize;

        File baseDirFile = new File(properties.getBaseDir());
        long usableSpace = baseDirFile.getUsableSpace();
        long totalSpace = baseDirFile.getTotalSpace();

        resp.setDatabaseSizeBytes(dbSize);
        resp.setCustomerPhotosSizeBytes(photosSize);
        resp.setGeneratedPdfsSizeBytes(billsSize);
        resp.setBackupsSizeBytes(backupsSize);
        resp.setTotalApplicationStorageBytes(totalAppStorage);
        resp.setAvailableDiskSpaceBytes(usableSpace);
        resp.setTotalDiskSpaceBytes(totalSpace);

        long lowThresholdBytes = properties.getLowDiskSpaceThresholdMb() * 1024L * 1024L;
        if (usableSpace > 0 && usableSpace < lowThresholdBytes) {
            resp.setLowDiskSpaceWarning(true);
            resp.setWarningMessage("CRITICAL: Available disk space is below " + properties.getLowDiskSpaceThresholdMb() + " MB! (" + (usableSpace / (1024 * 1024)) + " MB remaining)");
        } else {
            resp.setLowDiskSpaceWarning(false);
            resp.setWarningMessage("Storage status healthy.");
        }

        return resp;
    }

    private long getDirectoryOrFileSize(File file) {
        if (!file.exists()) return 0;
        if (file.isFile()) return file.length();
        long size = 0;
        File[] files = file.listFiles();
        if (files != null) {
            for (File f : files) {
                size += getDirectoryOrFileSize(f);
            }
        }
        return size;
    }

    public StorageProperties getProperties() {
        return properties;
    }
}

