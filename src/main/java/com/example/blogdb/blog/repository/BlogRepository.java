package com.example.blogdb.blog.repository;

import com.example.blogdb.blog.domain.Blog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlogRepository extends JpaRepository<Blog, Long> {

    Optional<Blog> findTopByOrderBySavedDateDesc();
}
