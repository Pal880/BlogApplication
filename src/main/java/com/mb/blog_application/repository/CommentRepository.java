package com.mb.blog_application.repository;

import com.mb.blog_application.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment,Long> {

    Page<Comment> findByPostId(Long postId, Pageable pageable);

    @Query("select c.user.id from Comment c where c.id = :id")
    Optional<Long> findOwnerIdById(@Param("id") Long id);

    @Query("select c.post.id from Comment c where c.id = :id")
    Optional<Long> findPostIdById(@Param("id") Long id);
}
