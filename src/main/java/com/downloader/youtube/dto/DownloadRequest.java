package com.downloader.youtube.dto;

import lombok.Data;

@Data
public class DownloadRequest {
    private String url;
    private String quality; // e.g., "1080", "720", "480"
}