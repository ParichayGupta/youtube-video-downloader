package com.downloader.youtube.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class VideoDownloadService {

    @Value("${app.yt-dlp.path}")
    private String ytDlpPath;

    @Value("${app.ffmpeg.path}")
    private String ffmpegPath;

    @Value("${app.download.path}")
    private String downloadPath;

    @Value("${app.yt-dlp.cookies}")
    private String cookiesPath;

    public String downloadVideo(String videoUrl, String quality) {
        try {
            // 1. Initialize the command list
            List<String> command = new ArrayList<>();
            command.add(ytDlpPath);

            // 2. Add FFmpeg location
            command.add("--ffmpeg-location");
            command.add(ffmpegPath);

            // 3. Add Cookies ONLY if the file is present on the machine
            File cookieFile = new File(cookiesPath);
            if (cookieFile.exists() && !cookiesPath.isEmpty()) {
                command.add("--cookies");
                command.add(cookiesPath);
                System.out.println("Using authenticated session via cookies.");
            } else {
                // Fallback: Use mobile client spoofing to reduce bot-check risk
                command.add("--extractor-args");
                command.add("youtube:player_client=android,web");
                System.out.println("No cookies found. Using mobile client spoofing.");
            }

            // 4. Add the rest of the standard arguments
            command.add("-f");
            command.add(String.format("bestvideo[height<=%s]+bestaudio/best", quality));
            command.add("--merge-output-format");
            command.add("mp4");
            command.add("-o");
            command.add(downloadPath + "%(title)s.%(ext)s");
            command.add(videoUrl);

            // 5. Execute
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Log output for debugging
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("yt-dlp: " + line);
                }
            }

            return (process.waitFor() == 0) ? "Success" : "Failed";

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}