package com.example.blogsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentCreateRequest {

    @NotNull(message = "postId is required")
    private Long postId;

    @NotBlank(message = "content is required")
    private String content;
}
