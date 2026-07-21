package com.example.blogsystem.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.blogsystem.dto.PostCreateRequest;
import com.example.blogsystem.entity.Post;
import com.example.blogsystem.vo.PostVO;

public interface PostService extends IService<Post> {

    PostVO createPost(PostCreateRequest request, Long authorId);

    IPage<PostVO> pagePosts(long page, long size);

    PostVO getPostDetail(Long id);

    void deletePost(Long id, Long currentUserId);
}
