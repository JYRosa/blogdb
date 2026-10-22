package com.example.blogdb.post.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageStorageServiceTest {

    @TempDir
    Path tempDirectory;

    @Test
    void 이미지_파일을_저장하고_공개_경로를_반환한다() {
        ImageStorageService service = new ImageStorageService(
                tempDirectory.toString()
        );
        MockMultipartFile image = new MockMultipartFile(
                "contentFiles",
                "sample.png",
                "image/png",
                new byte[]{1, 2, 3}
        );

        String location = service.store(image);
        Path savedFile = tempDirectory.resolve("images")
                .resolve(Path.of(location).getFileName());

        assertTrue(location.startsWith("/uploads/images/"));
        assertTrue(Files.exists(savedFile));

        service.delete(location);

        assertFalse(Files.exists(savedFile));
    }

    @Test
    void 이미지가_아닌_파일은_거부한다() {
        ImageStorageService service = new ImageStorageService(
                tempDirectory.toString()
        );
        MockMultipartFile textFile = new MockMultipartFile(
                "contentFiles",
                "memo.txt",
                "text/plain",
                "not image".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.store(textFile)
        );
    }
}
