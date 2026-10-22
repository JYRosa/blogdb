package com.example.blogdb.post.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageService {

    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp"
    );
    private static final String PUBLIC_PREFIX = "/uploads/images/";

    private final Path imageDirectory;

    public ImageStorageService(
            @Value("${app.upload.root-dir:uploads}") String uploadRootDirectory
    ) {
        this.imageDirectory = Path.of(uploadRootDirectory)
                .toAbsolutePath()
                .normalize()
                .resolve("images");
    }

    public void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("이미지 파일을 선택하세요.");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException(
                    "이미지 파일은 10MB 이하만 업로드할 수 있습니다."
            );
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "이미지 형식의 파일만 업로드할 수 있습니다."
            );
        }

        extensionOf(file.getOriginalFilename());
    }

    public String store(MultipartFile file) {
        validateImage(file);

        String extension = extensionOf(file.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + "." + extension;
        Path target = imageDirectory.resolve(storedFileName).normalize();

        if (!target.startsWith(imageDirectory)) {
            throw new IllegalStateException("올바르지 않은 이미지 저장 경로입니다.");
        }

        try {
            Files.createDirectories(imageDirectory);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(
                        inputStream,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "이미지 파일을 저장하지 못했습니다.",
                    e
            );
        }

        return PUBLIC_PREFIX + storedFileName;
    }

    public void delete(String location) {
        if (location == null || !location.startsWith(PUBLIC_PREFIX)) {
            return;
        }

        String storedFileName = location.substring(PUBLIC_PREFIX.length());
        Path target = imageDirectory.resolve(storedFileName).normalize();

        if (!target.startsWith(imageDirectory)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // DB 저장 실패 후 정리 작업이므로 원래 예외를 유지한다.
        }
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("이미지 파일 이름을 확인하세요.");
        }

        int dotIndex = originalFilename.lastIndexOf('.');

        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            throw new IllegalArgumentException(
                    "이미지 파일의 확장자를 확인하세요."
            );
        }

        String extension = originalFilename.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "JPG, PNG, GIF, WEBP 이미지만 업로드할 수 있습니다."
            );
        }

        return extension;
    }
}
