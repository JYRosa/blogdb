package com.example.blogdb.post.dto;

import com.example.blogdb.post.domain.Post;

import java.time.LocalDateTime;
import java.util.List;

public record PostDetailResponse(
        Long id,
        String title,
        LocalDateTime createdAt,
        List<PostContentResponse> contents
) {
    public static PostDetailResponse from(Post post) {
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getCreatedAt(),
                post.getContents().stream()
                        .map(PostContentResponse::from)
                        .toList()
        );
    }
}
