package com.example.blogdb.service;

import com.example.blogdb.dto.BlogTitleDTO;
import com.example.blogdb.entity.Blog;
import com.example.blogdb.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;

    public BlogTitleDTO saveTitle(String title) {
        Blog blog = new Blog(title);
        Blog savedBlog = blogRepository.save(blog);

        return toDto(savedBlog);
    }

    public BlogTitleDTO getLatestTitle() {
        Blog blog = blogRepository.findTopByOrderBySavedDateDesc()
                .orElse(null);

        if (blog == null) {
            return null;
        }

        return toDto(blog);
    }

    private BlogTitleDTO toDto(Blog blog) {
        return new BlogTitleDTO(
                blog.getTitle(),
                blog.getSavedDate()
        );
    }
}