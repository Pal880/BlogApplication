package com.mb.blog_application.service;

import com.mb.blog_application.dto.CommentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {


    String addComment(CommentDTO dto, Long postId,Long userId);
    Page<CommentDTO> getComments(Long postId, Pageable pageable);
    String updateComment(Long commentId, CommentDTO dto);
    String deleteComment(Long commentId);;
}
