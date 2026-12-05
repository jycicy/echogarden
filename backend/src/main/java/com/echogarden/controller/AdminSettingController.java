package com.echogarden.controller;

import com.echogarden.service.SiteSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingController {

    private final SiteSettingService siteSettingService;

    public AdminSettingController(SiteSettingService siteSettingService) {
        this.siteSettingService = siteSettingService;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> get() {
        return ResponseEntity.ok(siteSettingService.getAllSettings());
    }

    @PutMapping
    public ResponseEntity<Map<String, String>> update(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(siteSettingService.updateSettings(payload));
    }
}
