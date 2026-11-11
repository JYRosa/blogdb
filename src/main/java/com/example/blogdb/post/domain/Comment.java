package com.example.blogdb.post.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment {

    public static final int MAX_AUTHOR_LENGTH = 40;
    public static final int MAX_CONTENT_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Column(nullable = false, length = MAX_AUTHOR_LENGTH)
    private String author;

    @Column(nullable = false, length = MAX_CONTENT_LENGTH)
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Comment(Post post, String author, String content) {
        this.post = post;
        this.author = validate(author, MAX_AUTHOR_LENGTH, "작성자");
        this.content = validate(content, MAX_CONTENT_LENGTH, "댓글 내용");
        this.createdAt = LocalDateTime.now();
    }

    private static String validate(String value, int maxLength, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " 입력이 필요합니다.");
        }

        String trimmed = value.strip();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(label + " 입력은 " + maxLength + "자 이하로 제한됩니다.");
        }

        return trimmed;
    }
}
