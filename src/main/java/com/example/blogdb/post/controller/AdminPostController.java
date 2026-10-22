package com.example.blogdb.post.controller;

import com.example.blogdb.post.dto.PostCreateRequest;
import com.example.blogdb.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/posts")
@RequiredArgsConstructor
public class AdminPostController {

    private final PostService postService;

    @GetMapping("/new")
    public String writeForm(Model model) {
        if (!model.containsAttribute("contentRows")) {
            model.addAttribute(
                    "contentRows",
                    List.of(new ContentRow("TEXT", ""))
            );
        }

        return "admin/post-form";
    }

    @PostMapping
    public String create(
            @RequestParam(defaultValue = "") String title,
            @RequestParam List<String> contentTypes,
            @RequestParam List<String> contentValues,
            @RequestParam List<MultipartFile> contentFiles,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        PostCreateRequest request = new PostCreateRequest(
                title,
                contentTypes,
                contentValues,
                contentFiles
        );

        try {
            Long postId = postService.create(request);
            redirectAttributes.addFlashAttribute(
                    "postSuccess",
                    "게시글을 저장했습니다."
            );
            return "redirect:/posts/" + postId;
        } catch (IllegalArgumentException e) {
            model.addAttribute("postError", e.getMessage());
            model.addAttribute("titleInput", request.title());
            model.addAttribute("contentRows", toRows(request));
            return "admin/post-form";
        }
    }

    private List<ContentRow> toRows(PostCreateRequest request) {
        List<String> types = request.contentTypes();
        List<String> values = request.contentValues();

        if (types == null || values == null || types.isEmpty()) {
            return List.of(new ContentRow("TEXT", ""));
        }

        int rowCount = Math.min(types.size(), values.size());
        List<ContentRow> rows = new ArrayList<>();

        for (int index = 0; index < rowCount; index++) {
            rows.add(new ContentRow(types.get(index), values.get(index)));
        }

        return rows.isEmpty()
                ? List.of(new ContentRow("TEXT", ""))
                : rows;
    }

    public record ContentRow(String type, String value) {
    }
}
