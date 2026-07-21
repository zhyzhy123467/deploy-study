package com.example.blogsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.blogsystem.dto.CommentCreateRequest;
import com.example.blogsystem.entity.Comment;
import com.example.blogsystem.vo.CommentVO;
import java.util.List;

public interface CommentService extends IService<Comment> {

    CommentVO createComment(CommentCreateRequest request, Long userId);

    List<CommentVO> listByPostId(Long postId);
}
