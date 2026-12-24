package com.group.cover_hub.security.service;

import com.group.cover_hub.common.model.entity.Comment;
import com.group.cover_hub.common.model.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentAccessService {
    private final CurrentUserService currentUserService;

    public void checkOwnership(Comment comment) {
        if (!comment.getUser().getId().equals(currentUserService.getCurrentUserId())) {
            throw new AccessDeniedException("Действие доступно только автору комментария");
        }
    }

    public void checkOwnershipOrAdmin(Comment comment) {
        if (currentUserService.getCurrentUser().getRole() != UserRole.ROLE_ADMIN) {
            checkOwnership(comment);
        }
    }
}
