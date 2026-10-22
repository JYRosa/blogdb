package com.example.blogdb.post.dto;

import com.example.blogdb.post.domain.ContentModule;
import com.example.blogdb.post.domain.ContentType;

public record PostContentResponse(
        ContentType type,
        String text,
        String location
) {
    public static PostContentResponse from(ContentModule content) {
        return new PostContentResponse(
                content.getType(),
                content.getText(),
                content.getLocation()
        );
    }
}
