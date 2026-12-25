package com.mb.blog_application.security;

import com.mb.blog_application.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("commentSecurity")
public class CommentSecurity {

    @Autowired
    private CommentRepository commentRepository;

    public boolean canModify(Long commentId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }

        // Admin can manage any comment
        if (SecurityUtils.isAdmin()) {
            return true;
        }

        // Otherwise only the person who wrote the comment
        return commentRepository.findOwnerIdById(commentId)
                .map(currentUserId::equals)
                .orElse(false);
    }
}