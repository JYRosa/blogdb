package com.example.blogdb.post.dto;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public record PostCreateRequest(
        String title,
        List<String> contentTypes,
        List<String> contentValues,
        List<MultipartFile> contentFiles
) {
}
