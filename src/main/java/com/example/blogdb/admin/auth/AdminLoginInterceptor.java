package com.example.blogdb.admin.auth;

import com.example.blogdb.admin.dto.AdminLoginInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AdminLoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {
        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute(AdminSession.LOGIN_ADMIN)
                instanceof AdminLoginInfo)) {

            response.sendRedirect(
                    request.getContextPath() + "/admin/login"
            );

            return false;
        }

        return true;
    }
}