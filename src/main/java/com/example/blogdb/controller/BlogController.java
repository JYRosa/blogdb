package com.example.blogdb.controller;

import com.example.blogdb.dto.BlogTitleDTO;
import com.example.blogdb.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @GetMapping("/blog")
    public String saveBlog(@RequestParam String title, Model model) {
        BlogTitleDTO blog = blogService.saveTitle(title);

        model.addAttribute("blog", blog);

        return "save-complete";
    }

    @GetMapping("/blog/latest")
    public String getLatestBlog(Model model) {
        BlogTitleDTO blog = blogService.getLatestTitle();

        model.addAttribute("blog", blog);

        return "latest-title";
    }
}