package dev.kakrizky.lontar.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Local disk file storage for the demo. Files are served via /uploads/ static mapping.
 * Switch to candi-saas-storage (S3) by providing candi.storage.access-key.
 */
@Service
public class LocalStorageService {

    private final Path uploadDir;

    public LocalStorageService(@Value("${lontar.upload-dir:./uploads}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir);
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create upload directory: " + uploadDir, e);
        }
    }

    public String store(MultipartFile file, String subPath) throws IOException {
        if (file == null || file.isEmpty()) return null;

        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID() + ext;

        Path dir = uploadDir.resolve(subPath);
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        file.transferTo(target.toFile());

        return "/uploads/" + subPath + "/" + filename;
    }
}
