package com.example.blogdb.admin.dto;

import java.nio.charset.StandardCharsets;

public record AdminSignupRequest(
        String username,
        String password,
        String passwordConfirm
) {

    public void validate() {
        if (username == null
                || !username.matches("[a-zA-Z0-9_]{4,50}")) {
            throw new IllegalArgumentException(
                    "아이디는 영문, 숫자, 밑줄(_)을 사용하여 4~50자로 입력하세요."
            );
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "비밀번호를 입력하세요."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "비밀번호는 8자 이상 입력하세요."
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "비밀번호는 UTF-8 기준 72바이트 이하로 입력하세요."
            );
        }

        if (!password.equals(passwordConfirm)) {
            throw new IllegalArgumentException(
                    "비밀번호와 비밀번호 확인이 일치하지 않습니다."
            );
        }
    }
}