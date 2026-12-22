package com.mb.blog_application.security;

import com.mb.blog_application.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("postSecurity")
public class PostSecurity {

    @Autowired
    private  PostRepository postRepository;

    public boolean canModify(Long postId) {
        if (SecurityUtils.isAdmin()) {
            return true;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }
        return postRepository.findOwnerIdById(postId)
                .map(currentUserId::equals)
                .orElse(false);
    }
}