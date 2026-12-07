package org.delcom.ifs25050springbootsopanchat.adapter.storage;

import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IFileStorage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class LocalFileStorage implements IFileStorage {
    private static final long MAX_SIZE_BYTES = 8L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".png", ".jpg", ".jpeg", ".webp", ".pdf");

    private final Path rootDir;

    public LocalFileStorage(Path rootDir) {
        this.rootDir = rootDir;
    }

    @Override
    public String store(String originalFilename, InputStream content, long sizeBytes) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new ValidationException("Nama file tidak valid.");
        }
        if (sizeBytes <= 0 || sizeBytes > MAX_SIZE_BYTES) {
            throw new ValidationException("Ukuran file harus antara 1 byte hingga 8 MB.");
        }
        String ext = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new ValidationException("Format file tidak didukung. Gunakan PNG, JPG, WEBP, atau PDF.");
        }
        try {
            Files.createDirectories(rootDir);
            String storedName = UUID.randomUUID() + ext;
            Path target = rootDir.resolve(storedName);
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + storedName;
        } catch (IOException e) {
            throw new ValidationException("Gagal menyimpan file upload: " + e.getMessage());
        }
    }

    private static String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }
}
