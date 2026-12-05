package com.callbridge.callbridge_backend.controller;

import com.callbridge.callbridge_backend.entity.Recording;
import com.callbridge.callbridge_backend.repository.CallRecordRepository;
import com.callbridge.callbridge_backend.repository.RecordingRepository;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recordings")
public class RecordingController {
    private static final Path UPLOAD_DIR = Path.of("uploads", "recordings");

    private final RecordingRepository recordingRepository;
    private final CallRecordRepository callRecordRepository;

    public RecordingController(RecordingRepository recordingRepository, CallRecordRepository callRecordRepository) {
        this.recordingRepository = recordingRepository;
        this.callRecordRepository = callRecordRepository;
    }

    @GetMapping
    public List<Recording> getRecordings() {
        return recordingRepository.findAll();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Recording createRecording(
            @RequestParam String recordingId,
            @RequestParam String label,
            @RequestParam(required = false) String duration,
            @RequestParam MultipartFile file
    ) {
        if (isBlank(recordingId) || isBlank(label)) {
            throw badRequest("Recording ID and label are required");
        }

        Recording recording = new Recording();
        recording.setRecordingId(recordingId.trim());
        recording.setLabel(label.trim());
        recording.setDuration(isBlank(duration) ? null : duration.trim());
        recording.setFileUrl(saveFile(file));
        return recordingRepository.save(recording);
    }

    @PutMapping(value = "/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Recording uploadRecordingFile(@PathVariable Long id, @RequestParam MultipartFile file) {
        Recording recording = recordingRepository.findById(id)
                .orElseThrow(() -> notFound("Recording not found"));

        deleteFileIfPresent(recording.getFileUrl());
        recording.setFileUrl(saveFile(file));
        return recordingRepository.save(recording);
    }

    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> getRecordingFile(@PathVariable String filename) {
        try {
            Path file = UPLOAD_DIR.resolve(filename).normalize();
            if (!file.startsWith(UPLOAD_DIR.normalize())) {
                throw notFound("Recording file not found");
            }

            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw notFound("Recording file not found");
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (MalformedURLException ex) {
            throw notFound("Recording file not found");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecording(@PathVariable Long id) {
        Recording recording = recordingRepository.findById(id)
                .orElseThrow(() -> notFound("Recording not found"));

        if (callRecordRepository.countByRecording_Id(id) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recording is used by call records");
        }

        deleteFileIfPresent(recording.getFileUrl());
        recordingRepository.delete(recording);
        return ResponseEntity.noContent().build();
    }

    private String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw badRequest("Audio file is required");
        }

        try {
            Files.createDirectories(UPLOAD_DIR);
            String extension = getExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + extension;
            Path destination = UPLOAD_DIR.resolve(filename).normalize();
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return "/api/recordings/files/" + filename;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store audio file");
        }
    }

    private String getExtension(String originalFilename) {
        if (isBlank(originalFilename)) {
            return ".audio";
        }

        String cleaned = Path.of(originalFilename).getFileName().toString();
        int dotIndex = cleaned.lastIndexOf('.');
        if (dotIndex < 0) {
            return ".audio";
        }

        return cleaned.substring(dotIndex).toLowerCase();
    }

    private void deleteFileIfPresent(String fileUrl) {
        if (isBlank(fileUrl) || !fileUrl.startsWith("/api/recordings/files/")) {
            return;
        }

        String filename = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
        Path file = UPLOAD_DIR.resolve(filename).normalize();
        if (!file.startsWith(UPLOAD_DIR.normalize())) {
            return;
        }

        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
