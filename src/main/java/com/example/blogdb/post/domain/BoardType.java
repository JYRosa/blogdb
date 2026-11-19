package com.example.blogdb.post.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BoardType {
    BLOG("블로그"),
    NOTICE("공지사항"),
    FREE("자유게시판");

    private final String label;
}
