package com.mb.blog_application.service;

import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Posts;

import java.util.List;

public interface PostService {

    Posts createPost(PostCreateDTO dto);
    String updatePost(PostCreateDTO dto, int id);
    void   deletePost(Long Id);
    List<PostCreateDTO> getPosts();
    PostCreateDTO getBlogById(Long id);
}
