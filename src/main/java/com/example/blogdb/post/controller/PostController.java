package com.example.blogdb.post.controller;

import com.example.blogdb.post.domain.Comment;
import com.example.blogdb.post.dto.PostDetailResponse;
import com.example.blogdb.post.service.CommentService;
import com.example.blogdb.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final CommentService commentService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("posts", postService.findAll());
        return "post/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        PostDetailResponse post = postService.findById(id)
                .orElseThrow(PostController::postNotFound);

        model.addAttribute("post", post);
        model.addAttribute("comments", commentService.findByPostId(id));
        return "post/detail";
    }

    @PostMapping("/{id}/comments")
    public String addComment(
            @PathVariable Long id,
            @RequestParam(defaultValue = "") String author,
            @RequestParam(defaultValue = "") String content,
            RedirectAttributes redirectAttributes
    ) {
        try {
            commentService.create(id, author, content)
                    .orElseThrow(PostController::postNotFound);
            redirectAttributes.addFlashAttribute("commentSuccess", "댓글을 저장했습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("commentError", e.getMessage());
            if (author.length() <= Comment.MAX_AUTHOR_LENGTH) {
                redirectAttributes.addFlashAttribute("commentAuthor", author);
            }
            if (content.length() <= Comment.MAX_CONTENT_LENGTH) {
                redirectAttributes.addFlashAttribute("commentContent", content);
            }
        }

        return "redirect:/posts/" + id + "#comments";
    }

    private static ResponseStatusException postNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다.");
    }
}
