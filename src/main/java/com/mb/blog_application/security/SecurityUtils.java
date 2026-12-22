package com.mb.blog_application.security;

import com.mb.blog_application.entity.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {}

    /** The logged-in user, or empty if nobody is logged in. */
    public static Optional<CustomUserDetails> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && auth.getPrincipal() instanceof CustomUserDetails user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public static boolean isLoggedIn() {
        return getCurrentUser().isPresent();
    }

    public static boolean isAdmin() {
        return getCurrentUser()
                .map(u -> u.getRole() == Role.ADMIN)
                .orElse(false);
    }

    public static Long getCurrentUserId() {
        return getCurrentUser().map(CustomUserDetails::getId).orElse(null);
    }
}