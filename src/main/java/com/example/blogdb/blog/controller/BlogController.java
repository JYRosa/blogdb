package com.example.blogdb.blog.controller;

import com.example.blogdb.blog.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @GetMapping
    public String save(@RequestParam String title, Model model) {
        model.addAttribute("blog", blogService.saveTitle(title));
        return "blog/saved";
    }

    @GetMapping("/latest")
    public String latest(Model model) {
        model.addAttribute("blog", blogService.findLatestTitle().orElse(null));
        return "blog/latest";
    }
}
