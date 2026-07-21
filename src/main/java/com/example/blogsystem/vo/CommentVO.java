package com.example.blogsystem.vo;

import com.example.blogsystem.entity.Comment;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentVO {

    private Long id;

    private Long postId;

    private Long userId;

    private String username;

    private String content;

    private LocalDateTime createdAt;

    public static CommentVO from(Comment comment, String username) {
        return CommentVO.builder()
                .id(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .username(username)
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
