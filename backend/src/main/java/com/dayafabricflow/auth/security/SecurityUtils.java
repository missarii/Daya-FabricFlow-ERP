package com.dayafabricflow.auth.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static UserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal;
        }
        return null;
    }

    public static Long currentUserId() {
        UserPrincipal p = currentUser();
        return p != null ? p.getId() : 1L;
    }

    public static String currentUsername() {
        UserPrincipal p = currentUser();
        return p != null ? p.getUsername() : "system";
    }
}
