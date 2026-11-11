package com.example.blogdb.post;

import com.example.blogdb.post.domain.Post;
import com.example.blogdb.post.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class PostCommentFlowTest {

    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private PostRepository postRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    void 게시판에서_상세로_이동하면_본문과_해당_글의_댓글만_표시한다() throws Exception {
        Post first = new Post("제주도 여행");
        first.addText("첫 번째 문단");
        first.addImage("/uploads/images/jeju.jpg");
        first.addText("두 번째 문단");
        Long firstId = postRepository.save(first).getId();
        Long secondId = postRepository.save(new Post("두 번째 게시글")).getId();

        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/posts/" + firstId + "\"")))
                .andExpect(content().string(containsString("제주도 여행")));

        mockMvc.perform(post("/posts/{id}/comments", firstId)
                        .param("author", "방문자")
                        .param("content", "<b>여행기 잘 봤습니다.</b>"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + firstId + "#comments"))
                .andExpect(flash().attribute("commentSuccess", "댓글을 저장했습니다."));

        mockMvc.perform(get("/posts/{id}", firstId))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder(
                        "첫 번째 문단", "/uploads/images/jeju.jpg", "두 번째 문단",
                        "방문자", "&lt;b&gt;여행기 잘 봤습니다.&lt;/b&gt;")));

        mockMvc.perform(get("/posts/{id}", secondId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("아직 댓글이 없습니다.")))
                .andExpect(content().string(not(containsString("여행기 잘 봤습니다."))))
                .andExpect(content().string(not(containsString("첫 번째 문단"))));
    }

    @Test
    void 공백_댓글은_저장하지_않고_오류와_작성자를_돌려준다() throws Exception {
        Long postId = postRepository.save(new Post("댓글 검증")).getId();

        mockMvc.perform(post("/posts/{id}/comments", postId)
                        .param("author", "방문자")
                        .param("content", " \t\n "))
                .andExpect(redirectedUrl("/posts/" + postId + "#comments"))
                .andExpect(flash().attribute("commentError", "댓글 내용 입력이 필요합니다."))
                .andExpect(flash().attribute("commentAuthor", "방문자"));

        mockMvc.perform(get("/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("아직 댓글이 없습니다.")));
    }

    @Test
    void 없는_게시글의_상세_조회와_댓글_작성은_404를_반환한다() throws Exception {
        mockMvc.perform(get("/posts/{id}", -1L))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/posts/{id}/comments", -1L)
                        .param("author", "방문자")
                        .param("content", "댓글"))
                .andExpect(status().isNotFound());
    }
}
