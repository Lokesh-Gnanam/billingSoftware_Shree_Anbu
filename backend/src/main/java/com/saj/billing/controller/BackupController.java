package com.saj.billing.controller;

import com.saj.billing.dto.BackupResponse;
import com.saj.billing.service.BackupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/backup")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    @PostMapping("/run")
    public ResponseEntity<BackupResponse> runBackup(@RequestBody(required = false) Map<String, String> request) {
        String usbPath = request != null ? request.get("usbPath") : null;
        BackupResponse response = backupService.performBackup(usbPath);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/drives")
    public ResponseEntity<List<String>> getRemovableDrives() {
        return ResponseEntity.ok(backupService.detectRemovableDrives());
    }
}

