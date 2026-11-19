package com.example.blogdb.post.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "board_type", nullable = false, length = 16)
    @ColumnDefault("'BLOG'")
    private BoardType boardType;

    @OneToMany(
            mappedBy = "post",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("contentOrder ASC")
    private List<ContentModule> contents = new ArrayList<>();

    public Post(String title) {
        this(title, BoardType.BLOG);
    }

    public Post(String title, BoardType boardType) {
        this.title = title;
        this.boardType = boardType;
        this.createdAt = LocalDateTime.now();
    }

    public void addText(String text) {
        contents.add(ContentModule.text(this, text, contents.size()));
    }

    public void addImage(String location) {
        contents.add(ContentModule.image(this, location, contents.size()));
    }
}
