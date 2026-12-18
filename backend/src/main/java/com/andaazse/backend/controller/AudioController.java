
package com.andaazse.backend.controller;

import com.andaazse.backend.service.S3Service;
import com.andaazse.backend.service.GroqTranscribeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:5173")
public class AudioController {

    private final S3Service s3Service;
    private final GroqTranscribeService groqTranscribeService;

    public AudioController(
            S3Service s3Service,
            GroqTranscribeService groqTranscribeService) {
        this.s3Service = s3Service;
        this.groqTranscribeService = groqTranscribeService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadAudio(
            @RequestParam("file") MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please upload an audio file"));
            }

            String s3Key = s3Service.uploadAudio(file);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Audio uploaded successfully!",
                    "bucket", "andaaz-se-audio-nexora",
                    "s3Key", s3Key
            ));

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Audio upload failed: " + e.getMessage()));
        }
    }

    @PostMapping("/transcribe")
    public ResponseEntity<?> transcribeAudio(
            @RequestBody Map<String, String> request) {

        try {
            String s3Key = request.get("s3Key");

            if (s3Key == null || s3Key.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "s3Key is required"));
            }

            byte[] audioBytes = s3Service.downloadAudio(s3Key);

            String originalTranscript = groqTranscribeService.transcribeAudio(
        audioBytes,
        s3Key.substring(s3Key.lastIndexOf("/") + 1)
);

String englishTranscript =
        groqTranscribeService.translateToEnglish(originalTranscript);

return ResponseEntity.ok(Map.of(
        "status", "success",
        "message", "Audio transcribed and translated successfully!",
        "originalTranscript", originalTranscript,
        "transcript", englishTranscript,
        "language", "English"
));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Transcription failed: " + e.getMessage()));
        }
    }
}
