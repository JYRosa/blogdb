package com.example.blogdb.blog.controller;

import com.example.blogdb.blog.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @GetMapping
    public String titleSettings() {
        return "redirect:/admin#title-settings";
    }

    @GetMapping("/latest")
    public String latest(Model model) {
        model.addAttribute("blog", blogService.findLatestTitle().orElse(null));
        return "blog/latest";
    }
}
