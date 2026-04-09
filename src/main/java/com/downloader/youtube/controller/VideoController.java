package com.downloader.youtube.controller;

import com.downloader.youtube.dto.DownloadRequest;
import com.downloader.youtube.service.VideoDownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/videos")
@CrossOrigin(origins = "*") // Allows React to talk to Spring Boot
public class VideoController {

    @Autowired
    private VideoDownloadService downloadService;

    @PostMapping("/download")
    public ResponseEntity<String> handleDownload(@RequestBody DownloadRequest request) {
        if (request.getUrl() == null || request.getUrl().isEmpty()) {
            return ResponseEntity.badRequest().body("URL is required");
        }

        String quality = (request.getQuality() != null) ? request.getQuality() : "720";
        String result = downloadService.downloadVideo(request.getUrl(), quality);

        if (result.contains("Error") || result.contains("Failed")) {
            return ResponseEntity.internalServerError().body(result);
        }

        return ResponseEntity.ok(result);
    }
}