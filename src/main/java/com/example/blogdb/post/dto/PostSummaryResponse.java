package com.example.blogdb.post.dto;

import com.example.blogdb.post.domain.BoardType;
import com.example.blogdb.post.domain.Post;

import java.time.LocalDateTime;

public record PostSummaryResponse(
        Long id,
        String title,
        BoardType boardType,
        LocalDateTime createdAt
) {
    public static PostSummaryResponse from(Post post) {
        return new PostSummaryResponse(
                post.getId(),
                post.getTitle(),
                post.getBoardType(),
                post.getCreatedAt()
        );
    }
}
