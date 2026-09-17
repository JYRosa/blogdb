package com.example.blogdb.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class BlogTitleDTO {

    private final String title;
    private final LocalDateTime savedDate;

    public BlogTitleDTO(String title, LocalDateTime savedDate) {
        this.title = title;
        this.savedDate = savedDate;
    }
}