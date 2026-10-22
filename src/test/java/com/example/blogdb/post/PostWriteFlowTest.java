package com.example.blogdb.post;

import com.example.blogdb.admin.auth.AdminSession;
import com.example.blogdb.admin.dto.AdminLoginInfo;
import com.example.blogdb.admin.entity.AdminRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.upload.root-dir=build/test-uploads")
@Transactional
class PostWriteFlowTest {

    @Autowired
    private WebApplicationContext applicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext)
                .build();
    }

    @Test
    void 글과_업로드_이미지를_하나의_게시글로_저장한다() throws Exception {
        MockMultipartFile emptyTextRowFile = new MockMultipartFile(
                "contentFiles",
                "",
                "application/octet-stream",
                new byte[0]
        );
        MockMultipartFile imageFile = new MockMultipartFile(
                "contentFiles",
                "sample.png",
                "image/png",
                new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/admin/posts")
                        .file(emptyTextRowFile)
                        .file(imageFile)
                        .param("title", "업로드 테스트")
                        .param("contentTypes", "TEXT", "IMAGE")
                        .param("contentValues", "본문입니다.", "")
                        .sessionAttr(
                                AdminSession.LOGIN_ADMIN,
                                new AdminLoginInfo(
                                        1L,
                                        "test-admin",
                                        AdminRole.MAIN_ADMIN
                                )
                        ))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/posts/*"));
    }
}
