package com.mb.blog_application.service;

import com.mb.blog_application.dto.FilterDTO;
import com.mb.blog_application.dto.PostCreateDTO;
import com.mb.blog_application.entity.Post;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface PostService {

    Post createPost(PostCreateDTO dto);
    String updatePost(PostCreateDTO dto, Long id);
    void deletePost(Long Id);
    PostCreateDTO getBlogById(Long id);
    Page<PostCreateDTO> getPosts(String search, List<String> authors, List<Long> tagIds,LocalDate from, LocalDate to, String order, int start, int limit);
    FilterDTO getFilterData();
}
