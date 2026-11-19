package com.example.blogdb.post.dto;

import com.example.blogdb.post.domain.BoardType;
import com.example.blogdb.post.domain.Post;

import java.time.LocalDateTime;
import java.util.List;

public record PostDetailResponse(
        Long id,
        String title,
        BoardType boardType,
        LocalDateTime createdAt,
        List<PostContentResponse> contents
) {
    public static PostDetailResponse from(Post post) {
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getBoardType(),
                post.getCreatedAt(),
                post.getContents().stream()
                        .map(PostContentResponse::from)
                        .toList()
        );
    }
}
