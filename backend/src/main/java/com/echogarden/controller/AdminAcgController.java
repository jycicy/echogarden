package com.echogarden.controller;

import com.echogarden.entity.AcgItem;
import com.echogarden.service.AcgService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/acg")
public class AdminAcgController {

    private final AcgService acgService;

    public AdminAcgController(AcgService acgService) {
        this.acgService = acgService;
    }

    @PostMapping
    public ResponseEntity<AcgItem> create(@RequestBody AcgItem item) {
        return ResponseEntity.ok(acgService.create(item));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcgItem> update(@PathVariable Long id, @RequestBody AcgItem item) {
        return ResponseEntity.ok(acgService.update(id, item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        acgService.delete(id);
        return ResponseEntity.ok(Map.of("message", "已删除"));
    }
}
