package com.example.blogdb.blog.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/blog")
public class BlogController {

    @GetMapping
    public String titleSettings() {
        return "redirect:/admin#title-settings";
    }

    @GetMapping("/latest")
    public String latest() {
        return "redirect:/posts";
    }
}
