package com.echogarden.controller;

import com.echogarden.entity.MediaAsset;
import com.echogarden.service.MediaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/media")
public class AdminMediaController {

    private final MediaService mediaService;

    public AdminMediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/upload")
    public ResponseEntity<MediaAsset> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(mediaService.uploadImage(file));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "40") int size) {
        return ResponseEntity.ok(mediaService.listAssets(page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        mediaService.deleteAsset(id);
        return ResponseEntity.ok(Map.of("message", "图片资源已删除"));
    }
}
