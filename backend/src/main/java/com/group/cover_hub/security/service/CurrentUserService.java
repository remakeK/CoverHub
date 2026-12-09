package com.group.cover_hub.security.service;

import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.security.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    public CustomUserDetails getCurrentUserDetails() {
        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof CustomUserDetails userDetails)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Пользователь не аутентифицирован"
            );
        }

        return userDetails;
    }

    public User getCurrentUser() {
        return getCurrentUserDetails().getUser();
    }

    public Long getCurrentUserId() {
        return getCurrentUserDetails().getId();
    }
}