package com.example.blogdb.admin.dto;

import com.example.blogdb.admin.entity.AdminRole;

public record AdminLoginInfo(
        Long id,
        String username,
        AdminRole role
) {
}