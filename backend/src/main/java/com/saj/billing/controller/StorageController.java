package com.saj.billing.controller;

import com.saj.billing.dto.StorageDashboardResponse;
import com.saj.billing.service.StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/storage")
public class StorageController {

    private final StorageService storageService;

    public StorageController(StorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StorageDashboardResponse> getStorageDashboard() {
        return ResponseEntity.ok(storageService.getStorageDashboard());
    }
}

