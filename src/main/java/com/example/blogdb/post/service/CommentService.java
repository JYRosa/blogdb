package com.example.blogdb.post.service;

import com.example.blogdb.post.domain.Comment;
import com.example.blogdb.post.dto.CommentResponse;
import com.example.blogdb.post.repository.CommentRepository;
import com.example.blogdb.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public List<CommentResponse> findByPostId(Long postId) {
        return commentRepository.findByPost_IdOrderByIdAsc(postId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public Optional<Long> create(Long postId, String author, String content) {
        return postRepository.findById(postId)
                .map(post -> commentRepository.save(new Comment(post, author, content)).getId());
    }
}
