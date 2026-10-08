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

    @Transactional
    public BlogTitleResponse updateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "블로그 제목을 입력하세요."
            );
        }

        String trimmedTitle = title.strip();

        if (trimmedTitle.length() > 255) {
            throw new IllegalArgumentException(
                    "블로그 제목은 255자 이하로 입력하세요."
            );
        }

        Blog blog = blogRepository.findTopByOrderBySavedDateDesc()
                .orElse(null);

        if (blog == null) {
            blog = new Blog(trimmedTitle);
        } else {
            blog.changeTitle(trimmedTitle);
        }

        return BlogTitleResponse.from(
                blogRepository.save(blog)
        );
    }
}
