package com.example.blogdb.blog.dto;

import com.example.blogdb.blog.domain.Blog;

import java.time.LocalDateTime;

public record BlogTitleResponse(String title, LocalDateTime savedDate) {

    public static BlogTitleResponse from(Blog blog) {
        return new BlogTitleResponse(blog.getTitle(), blog.getSavedDate());
    }
}
