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

    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        Map<String, Object> detail = acgService.getDetail(id);
        if (detail == null) {
            return ResponseEntity.status(404).body(Map.of("error", "作品不存在"));
        }
        return ResponseEntity.ok(detail);
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<?> like(@PathVariable Long id) {
        try {
            int likesCount = acgService.incrementLike(id);
            return ResponseEntity.ok(Map.of("likesCount", likesCount));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}
