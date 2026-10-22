package com.example.blogdb.post.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PostTest {

    @Test
    void 글과_이미지_콘텐츠를_추가한_순서대로_보관한다() {
        Post post = new Post("제주도 여행");

        post.addText("제주도에 다녀왔습니다.");
        post.addImage("/uploads/image01.jpg");
        post.addText("성산일출봉에 갔습니다.");

        assertEquals(3, post.getContents().size());

        ContentModule first = post.getContents().get(0);
        assertEquals(ContentType.TEXT, first.getType());
        assertEquals("제주도에 다녀왔습니다.", first.getText());
        assertNull(first.getLocation());

        ContentModule second = post.getContents().get(1);
        assertEquals(ContentType.IMAGE, second.getType());
        assertNull(second.getText());
        assertEquals("/uploads/image01.jpg", second.getLocation());

        assertEquals(
                "성산일출봉에 갔습니다.",
                post.getContents().get(2).getText()
        );
    }
}
