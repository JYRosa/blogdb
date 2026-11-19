package com.example.blogdb.post.controller;

import com.example.blogdb.post.domain.BoardType;
import com.example.blogdb.post.domain.Comment;
import com.example.blogdb.post.dto.PostDetailResponse;
import com.example.blogdb.post.dto.PostSummaryResponse;
import com.example.blogdb.post.service.CommentService;
import com.example.blogdb.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
    public String list(
            @RequestParam(name = "board", required = false) BoardType boardType,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (page < 0 || page > Integer.MAX_VALUE / PostService.POSTS_PER_PAGE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호가 올바르지 않습니다.");
        }

        Page<PostSummaryResponse> posts = postService.findPage(boardType, page);
        if (page > 0 && posts.isEmpty()) {
            redirectAttributes.addAttribute("page", Math.max(0, posts.getTotalPages() - 1));
            if (boardType != null) {
                redirectAttributes.addAttribute("board", boardType.name());
            }
            return "redirect:/posts";
        }

        model.addAttribute("posts", posts.getContent());
        model.addAttribute("postPage", posts);
        model.addAttribute("boardTypes", BoardType.values());
        model.addAttribute("selectedBoard", boardType);
        return "post/list";
    }

    @GetMapping("/free/new")
    public String freeWriteForm() {
        return "post/free-form";
    }

    @PostMapping("/free")
    public String createFreePost(
            @RequestParam(defaultValue = "") String title,
            @RequestParam(defaultValue = "") String content,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Long postId = postService.createFreePost(title, content);
            redirectAttributes.addFlashAttribute("postSuccess", "게시글을 저장했습니다.");
            return "redirect:/posts/" + postId;
        } catch (IllegalArgumentException e) {
            model.addAttribute("postError", e.getMessage());
            model.addAttribute("titleInput", title);
            model.addAttribute("contentInput", content);
            return "post/free-form";
        }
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
