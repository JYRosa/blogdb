package com.example.blogdb.home;

import com.example.blogdb.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PostService postService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute(
                "recentPosts",
                postService.findPage(null, 0).getContent()
        );
        return "home";
    }
}
