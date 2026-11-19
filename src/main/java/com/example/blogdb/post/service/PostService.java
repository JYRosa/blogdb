package com.example.blogdb.post.service;

import com.example.blogdb.post.domain.BoardType;
import com.example.blogdb.post.domain.ContentType;
import com.example.blogdb.post.domain.Post;
import com.example.blogdb.post.dto.PostCreateRequest;
import com.example.blogdb.post.dto.PostDetailResponse;
import com.example.blogdb.post.dto.PostSummaryResponse;
import com.example.blogdb.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ArrayList;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostService {

    public static final int POSTS_PER_PAGE = 5;
    private static final int MAX_CONTENT_MODULES = 30;

    private final PostRepository postRepository;
    private final ImageStorageService imageStorageService;

    @Transactional
    public Long create(BoardType boardType, PostCreateRequest request) {
        String title = validateTitle(request.title());
        List<String> types = request.contentTypes();
        List<String> values = request.contentValues();
        List<MultipartFile> files = request.contentFiles();

        if (types == null || values == null || files == null
                || types.isEmpty()
                || types.size() != values.size()
                || types.size() != files.size()) {
            throw new IllegalArgumentException(
                    "본문 콘텐츠를 한 개 이상 입력하세요."
            );
        }

        if (types.size() > MAX_CONTENT_MODULES) {
            throw new IllegalArgumentException(
                    "본문 콘텐츠는 30개까지 추가할 수 있습니다."
            );
        }

        List<ContentType> parsedTypes = new ArrayList<>();

        for (int index = 0; index < types.size(); index++) {
            ContentType type = parseType(types.get(index));

            if (type == ContentType.TEXT) {
                validateText(values.get(index));
            } else {
                imageStorageService.validateImage(files.get(index));
            }

            parsedTypes.add(type);
        }

        Post post = new Post(title, boardType);
        List<String> storedImageLocations = new ArrayList<>();

        try {
            for (int index = 0; index < parsedTypes.size(); index++) {
                ContentType type = parsedTypes.get(index);

                if (type == ContentType.TEXT) {
                    post.addText(values.get(index).strip());
                } else {
                    String location = imageStorageService.store(files.get(index));
                    storedImageLocations.add(location);
                    post.addImage(location);
                }
            }

            return postRepository.save(post).getId();
        } catch (RuntimeException e) {
            storedImageLocations.forEach(imageStorageService::delete);
            throw e;
        }
    }

    @Transactional
    public Long createFreePost(String title, String content) {
        Post post = new Post(validateTitle(title), BoardType.FREE);
        validateText(content);
        post.addText(content.strip());
        return postRepository.save(post).getId();
    }

    public Page<PostSummaryResponse> findPage(BoardType boardType, int page) {
        Pageable pageable = PageRequest.of(
                page, POSTS_PER_PAGE, Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
        Page<Post> posts = boardType == null
                ? postRepository.findAll(pageable)
                : postRepository.findByBoardType(boardType, pageable);
        return posts.map(PostSummaryResponse::from);
    }

    public Optional<PostDetailResponse> findById(Long id) {
        return postRepository.findById(id)
                .map(PostDetailResponse::from);
    }

    public long countPosts() {
        return postRepository.count();
    }

    private String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("게시글 제목을 입력하세요.");
        }

        String trimmedTitle = title.strip();

        if (trimmedTitle.length() > 200) {
            throw new IllegalArgumentException(
                    "게시글 제목은 200자 이하로 입력하세요."
            );
        }

        return trimmedTitle;
    }

    private ContentType parseType(String type) {
        try {
            return ContentType.valueOf(type.toUpperCase(Locale.ROOT));
        } catch (NullPointerException | IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "본문 종류는 TEXT 또는 IMAGE여야 합니다."
            );
        }
    }

    private void validateText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("글 콘텐츠의 내용을 입력하세요.");
        }

        String trimmedValue = value.strip();

        if (trimmedValue.length() > 60_000) {
            throw new IllegalArgumentException(
                    "글 콘텐츠는 60,000자 이하로 입력하세요."
            );
        }
    }
}
