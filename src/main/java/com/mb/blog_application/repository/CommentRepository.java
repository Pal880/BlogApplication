package com.mb.blog_application.repository;

import com.mb.blog_application.entity.Comments;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comments,Long> {

    Page<Comments> findByPostId(Long postId, Pageable pageable);
}
