package com.example.blogsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.blogsystem.dto.CommentCreateRequest;
import com.example.blogsystem.entity.Comment;
import com.example.blogsystem.entity.User;
import com.example.blogsystem.exception.BusinessException;
import com.example.blogsystem.mapper.CommentMapper;
import com.example.blogsystem.mapper.PostMapper;
import com.example.blogsystem.mapper.UserMapper;
import com.example.blogsystem.service.CommentService;
import com.example.blogsystem.vo.CommentVO;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO createComment(CommentCreateRequest request, Long userId) {
        if (postMapper.selectById(request.getPostId()) == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "post not found");
        }

        Comment comment = Comment.builder()
                .postId(request.getPostId())
                .userId(userId)
                .content(request.getContent())
                .build();
        save(comment);

        User user = userMapper.selectById(userId);
        return CommentVO.from(comment, user == null ? null : user.getUsername());
    }

    @Override
    public List<CommentVO> listByPostId(Long postId) {
        if (postMapper.selectById(postId) == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "post not found");
        }

        List<Comment> comments = lambdaQuery()
                .eq(Comment::getPostId, postId)
                .orderByAsc(Comment::getCreatedAt)
                .list();

        Map<Long, User> usersById = loadUsersById(comments);
        return comments.stream()
                .map(comment -> CommentVO.from(comment, getUsername(usersById, comment.getUserId())))
                .toList();
    }

    private Map<Long, User> loadUsersById(List<Comment> comments) {
        var userIds = comments.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private String getUsername(Map<Long, User> usersById, Long userId) {
        User user = usersById.get(userId);
        return user == null ? null : user.getUsername();
    }
}
