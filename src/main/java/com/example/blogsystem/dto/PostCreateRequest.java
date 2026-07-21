package com.example.blogsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostCreateRequest {

    @NotBlank(message = "title is required")
    @Size(max = 200, message = "title length must be less than 200")
    private String title;

    @NotBlank(message = "content is required")
    private String content;
}
