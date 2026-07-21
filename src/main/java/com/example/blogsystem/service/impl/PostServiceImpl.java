package com.example.blogsystem.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.blogsystem.dto.PostCreateRequest;
import com.example.blogsystem.entity.Post;
import com.example.blogsystem.entity.User;
import com.example.blogsystem.exception.BusinessException;
import com.example.blogsystem.mapper.PostMapper;
import com.example.blogsystem.mapper.UserMapper;
import com.example.blogsystem.service.PostService;
import com.example.blogsystem.vo.PostVO;
import java.util.Collections;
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
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVO createPost(PostCreateRequest request, Long authorId) {
        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .authorId(authorId)
                .build();
        save(post);

        User author = userMapper.selectById(authorId);
        return PostVO.from(post, author == null ? null : author.getUsername());
    }

    @Override
    public IPage<PostVO> pagePosts(long page, long size) {
        Page<Post> postPage = lambdaQuery()
                .orderByDesc(Post::getCreatedAt)
                .page(Page.of(page, size));

        Map<Long, User> usersById = loadUsersById(postPage);
        Page<PostVO> voPage = Page.of(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        voPage.setRecords(postPage.getRecords().stream()
                .map(post -> PostVO.from(post, getUsername(usersById, post.getAuthorId())))
                .toList());
        return voPage;
    }

    @Override
    public PostVO getPostDetail(Long id) {
        Post post = getById(id);
        if (post == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "post not found");
        }

        User author = userMapper.selectById(post.getAuthorId());
        return PostVO.from(post, author == null ? null : author.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long id, Long currentUserId) {
        Post post = getById(id);
        if (post == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "post not found");
        }
        if (!Objects.equals(post.getAuthorId(), currentUserId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "only the author can delete this post");
        }
        removeById(id);
    }

    private Map<Long, User> loadUsersById(Page<Post> postPage) {
        var authorIds = postPage.getRecords().stream()
                .map(Post::getAuthorId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (authorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private String getUsername(Map<Long, User> usersById, Long authorId) {
        User user = usersById.get(authorId);
        return user == null ? null : user.getUsername();
    }
}
