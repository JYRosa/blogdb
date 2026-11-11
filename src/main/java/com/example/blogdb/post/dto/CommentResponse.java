package com.example.blogdb.post.dto;

import com.example.blogdb.post.domain.Comment;

import java.time.LocalDateTime;

public record CommentResponse(String author, String content, LocalDateTime createdAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(comment.getAuthor(), comment.getContent(), comment.getCreatedAt());
    }
}
