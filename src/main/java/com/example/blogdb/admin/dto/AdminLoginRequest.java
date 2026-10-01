package com.example.blogdb.admin.dto;

public record AdminLoginRequest(
        String username,
        String password
) {
}