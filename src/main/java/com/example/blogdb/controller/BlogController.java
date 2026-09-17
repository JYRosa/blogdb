package com.example.blogdb.controller;

import com.example.blogdb.dto.BlogTitleDTO;
import com.example.blogdb.service.AdminService;
import com.example.blogdb.service.BlogService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;
    private final AdminService adminService;

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/admin/login")
    public String adminLogin() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {
        if (!adminService.authenticate(username, password)) {
            model.addAttribute("loginError", "아이디 또는 비밀번호가 올바르지 않습니다.");
            return "admin-login";
        }

        session.setAttribute("adminUsername", username);
        return "redirect:/admin";
    }

    @GetMapping("/admin")
    public String admin(HttpSession session) {
        if (session.getAttribute("adminUsername") == null) {
            return "redirect:/admin/login";
        }

        return "admin";
    }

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
