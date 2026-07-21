package com.example.blogsystem.vo;

import com.example.blogsystem.entity.Post;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostVO {

    private Long id;

    private String title;

    private String content;

    private Long authorId;

    private String authorName;

    private LocalDateTime createdAt;

    public static PostVO from(Post post, String authorName) {
        return PostVO.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .authorId(post.getAuthorId())
                .authorName(authorName)
                .createdAt(post.getCreatedAt())
                .build();
    }
}
