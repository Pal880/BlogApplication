package com.mb.blog_application.service;

import com.mb.blog_application.dto.FilterDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Posts;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface PostService {

    Posts createPost(PostCreateDTO dto);
    String updatePost(PostCreateDTO dto, int id);
    void   deletePost(Long Id);
  //  List<PostCreateDTO> getPosts();
    PostCreateDTO getBlogById(Long id);
    Page<PostCreateDTO> getPostss(String search, List<String> authors, List<Long> tagIds,
                                 LocalDate from, LocalDate to, String order, int start, int limit);

    FilterDTO getFilterData();
}
