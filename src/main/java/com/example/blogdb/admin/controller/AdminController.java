package com.example.blogdb.admin.controller;

import com.example.blogdb.admin.auth.AdminSession;
import com.example.blogdb.admin.dto.AdminLoginRequest;
import com.example.blogdb.admin.dto.AdminSignupRequest;
import com.example.blogdb.admin.service.AdminService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.blogdb.admin.dto.AdminLoginInfo;
import java.util.Optional;
import com.example.blogdb.blog.service.BlogService;
import com.example.blogdb.post.service.PostService;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final BlogService blogService;
    private final PostService postService;

    @GetMapping
    public String dashboard(Model model) {
        String storedTitle = blogService.findLatestTitle()
                .map(response -> response.title())
                .orElse("");

        model.addAttribute(
                "blogTitle",
                storedTitle.isBlank() ? "미설정" : storedTitle
        );

        if (!model.containsAttribute("titleInput")) {
            model.addAttribute("titleInput", storedTitle);
        }

        model.addAttribute("adminCount", adminService.countAdmins());
        model.addAttribute("postCount", postService.countPosts());

        return "admin/dashboard";
    }

    @PostMapping("/blog/title")
    public String updateBlogTitle(
            @RequestParam(defaultValue = "") String title,
            RedirectAttributes redirectAttributes
    ) {
        try {
            blogService.updateTitle(title);

            redirectAttributes.addFlashAttribute(
                    "titleSuccess",
                    "블로그 제목이 변경되었습니다."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "titleError",
                    e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "titleInput",
                    title
            );
        }

        return "redirect:/admin#title-settings";
    }

    @GetMapping("/signup")
    public String signupForm() {
        return "admin/signup";
    }

    @PostMapping("/signup")
    public String signup(
            @ModelAttribute AdminSignupRequest request,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminService.createInitialAdmin(request);
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("signupError", e.getMessage());
            model.addAttribute("username", request.username());
            return "admin/signup";
        }

        redirectAttributes.addFlashAttribute(
                "signupSuccess",
                "관리자 계정이 생성되었습니다. 로그인해 주세요."
        );

        return "redirect:/admin/login";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(
            @ModelAttribute AdminLoginRequest request,
            HttpServletRequest servletRequest,
            Model model
    ) {
        Optional<AdminLoginInfo> result = adminService.authenticate(
                request.username(),
                request.password()
        );

        if (result.isEmpty()) {
            model.addAttribute(
                    "loginError",
                    "아이디 또는 비밀번호가 올바르지 않습니다."
            );

            return "admin/login";
        }

        AdminLoginInfo loginAdmin = result.get();

        HttpSession session = servletRequest.getSession();
        servletRequest.changeSessionId();

        session.setAttribute(
                AdminSession.LOGIN_ADMIN,
                loginAdmin
        );


        return "redirect:/admin";
    }

    @PostMapping("/logout")
        public String logout(
                HttpServletRequest request,
                HttpServletResponse response
        ) {
            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            Cookie sessionCookie = new Cookie("JSESSIONID", "");
            sessionCookie.setPath("/");
            sessionCookie.setMaxAge(0);
            sessionCookie.setHttpOnly(true);

            response.addCookie(sessionCookie);

            return "redirect:/";
        }
}
