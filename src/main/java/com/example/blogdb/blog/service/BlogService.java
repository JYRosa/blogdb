package com.example.blogdb.blog.service;

import com.example.blogdb.blog.domain.Blog;
import com.example.blogdb.blog.dto.BlogTitleResponse;
import com.example.blogdb.blog.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;

    @Transactional
    public BlogTitleResponse saveTitle(String title) {
        return BlogTitleResponse.from(blogRepository.save(new Blog(title)));
    }

    public Optional<BlogTitleResponse> findLatestTitle() {
        return blogRepository.findTopByOrderBySavedDateDesc()
                .map(BlogTitleResponse::from);
    }
}
