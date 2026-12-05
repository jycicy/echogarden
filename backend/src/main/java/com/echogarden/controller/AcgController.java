package com.echogarden.controller;

import com.echogarden.service.AcgService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/acg")
public class AcgController {

    private final AcgService acgService;

    public AcgController(AcgService acgService) {
        this.acgService = acgService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(acgService.list(category, status));
    }
}
