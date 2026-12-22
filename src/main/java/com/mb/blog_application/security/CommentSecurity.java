package com.mb.blog_application.security;

import com.mb.blog_application.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("commentSecurity")
public class CommentSecurity {

    @Autowired
    private  CommentRepository commentRepository;
    @Autowired
    private  PostSecurity postSecurity;

    public boolean canModify(Long commentId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }

        boolean isCommentOwner = commentRepository.findOwnerIdById(commentId)
                .map(currentUserId::equals)
                .orElse(false);
        if (isCommentOwner) {
            return true;
        }

        return commentRepository.findPostIdById(commentId)
                .map(postSecurity::canModify)
                .orElse(false);
    }
}