package com.example.blogsystem.controller;

import com.example.blogsystem.dto.CommentCreateRequest;
import com.example.blogsystem.service.CommentService;
import com.example.blogsystem.utils.JwtUser;
import com.example.blogsystem.vo.ApiResponse;
import com.example.blogsystem.vo.CommentVO;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ApiResponse<CommentVO> create(
            @Valid @RequestBody CommentCreateRequest request,
            @AuthenticationPrincipal JwtUser currentUser) {
        return ApiResponse.ok(commentService.createComment(request, currentUser.getId()));
    }

    @GetMapping("/post/{postId}")
    public ApiResponse<List<CommentVO>> listByPost(@PathVariable Long postId) {
        return ApiResponse.ok(commentService.listByPostId(postId));
    }
}
