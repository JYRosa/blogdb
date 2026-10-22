package com.example.blogdb.post.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

@Entity
@Table(name = "content_modules")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContentModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ContentType type;

    @Column(name = "text_value", columnDefinition = "TEXT")
    private String text;

    @Column(length = 500)
    private String location;

    @Column(name = "content_order", nullable = false)
    private int contentOrder;

    private ContentModule(
            Post post,
            ContentType type,
            String text,
            String location,
            int contentOrder
    ) {
        this.post = post;
        this.type = type;
        this.text = text;
        this.location = location;
        this.contentOrder = contentOrder;
    }

    static ContentModule text(Post post, String text, int contentOrder) {
        return new ContentModule(
                post,
                ContentType.TEXT,
                text,
                null,
                contentOrder
        );
    }

    static ContentModule image(
            Post post,
            String location,
            int contentOrder
    ) {
        return new ContentModule(
                post,
                ContentType.IMAGE,
                null,
                location,
                contentOrder
        );
    }
}
