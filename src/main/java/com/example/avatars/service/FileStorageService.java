package com.example.avatars.service;

import com.example.avatars.config.AppProperties;
import com.example.avatars.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private final AppProperties props;

    public FileStorageService(AppProperties props) {
        this.props = props;
    }

    public StoredFile storeAvatar(UUID userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.fail(HttpStatus.BAD_REQUEST, "avatar is required", Map.of("avatar", "File is required"));
        }

        long maxBytes = props.getUploads().getMaxAvatarBytes();
        if (file.getSize() > maxBytes) {
            throw ApiException.fail(HttpStatus.BAD_REQUEST, "avatar too large",
                    Map.of("avatar", "Max size is " + maxBytes + " bytes"));
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        String ext = switch (contentType) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> null;
        };

        if (ext == null) {
            throw ApiException.fail(HttpStatus.BAD_REQUEST, "Unsupported avatar type",
                    Map.of("avatar", "Allowed types: image/jpeg, image/png, image/webp"));
        }

        Path root = Path.of(props.getUploads().getDir()).toAbsolutePath().normalize();
        Path userDir = root.resolve(userId.toString());
        try {
            Files.createDirectories(userDir);
        } catch (IOException e) {
            throw ApiException.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to create upload directory", null, 500);
        }

        String filename = UUID.randomUUID() + "." + ext;
        Path target = userDir.resolve(filename);

        try {
            Path normalized = target.normalize();
            if (!normalized.startsWith(userDir)) {
                throw ApiException.fail(HttpStatus.BAD_REQUEST, "Invalid filename", Map.of("avatar", "Invalid filename"));
            }
            file.transferTo(normalized);
        } catch (IOException e) {
            throw ApiException.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store avatar", null, 500);
        }

        String relativePath = userId + "/" + filename;
        String publicUrl = props.getBaseUrl() + "/uploads/" + relativePath;

        return new StoredFile(relativePath, publicUrl);
    }

    public void deleteIfExists(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return;

        Path root = Path.of(props.getUploads().getDir()).toAbsolutePath().normalize();
        Path target = root.resolve(relativePath).normalize();
        if (!target.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
        }
    }

    public record StoredFile(String relativePath, String publicUrl) {}
}
