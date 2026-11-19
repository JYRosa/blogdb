package com.example.blogdb.post.repository;

import com.example.blogdb.post.domain.BoardType;
import com.example.blogdb.post.domain.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByBoardType(BoardType boardType, Pageable pageable);
}
