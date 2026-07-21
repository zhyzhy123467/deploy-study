package com.example.blogsystem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.blogsystem.dto.PostCreateRequest;
import com.example.blogsystem.service.PostService;
import com.example.blogsystem.utils.JwtUser;
import com.example.blogsystem.vo.ApiResponse;
import com.example.blogsystem.vo.PostVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    @PostMapping
    public ApiResponse<PostVO> create(
            @Valid @RequestBody PostCreateRequest request,
            @AuthenticationPrincipal JwtUser currentUser) {
        return ApiResponse.ok(postService.createPost(request, currentUser.getId()));
    }

    @GetMapping
    public ApiResponse<IPage<PostVO>> list(
            @RequestParam(defaultValue = "1") @Min(1) long page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size) {
        return ApiResponse.ok(postService.pagePosts(page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<PostVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(postService.getPostDetail(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUser currentUser) {
        postService.deletePost(id, currentUser.getId());
        return ApiResponse.ok(null);
    }
}
