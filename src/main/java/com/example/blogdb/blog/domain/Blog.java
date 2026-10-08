package com.example.blogdb.blog.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Blog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private LocalDateTime savedDate;

    public Blog(String title) {
        this.title = title;
        this.savedDate = LocalDateTime.now();
    }

    public void changeTitle(String title) {
        this.title = title;
        this.savedDate = LocalDateTime.now();
    }
}
