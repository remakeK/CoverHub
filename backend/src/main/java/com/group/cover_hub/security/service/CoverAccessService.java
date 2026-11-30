package com.group.cover_hub.security.service;

import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.entity.User;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.UserRole;
import com.group.cover_hub.repository.CoverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoverAccessService {

    private final CurrentUserService currentUserService;
    private final CoverRepository coverRepository;

    public void checkOwnershipOrAdmin(Cover cover) {
        User currentUser = currentUserService.getCurrentUser();

        boolean isAuthor = cover.getCreator().getId()
                .equals(currentUser.getId());

        boolean isAdmin =
                currentUser.getRole() == UserRole.ROLE_ADMIN;

        if (!isAuthor && !isAdmin) {
            throw new AccessDeniedException(
                    "Недостаточно прав для изменения кавера"
            );
        }
    }

    public void checkOwnershipOrAdmin(Long coverId) {
        checkOwnershipOrAdmin(findCover(coverId));
    }

    public void checkReadAccess(Cover cover) {
        if (cover.getStatus() == CoverStatus.PUBLISHED) {
            return;
        }

        checkOwnershipOrAdmin(cover);
    }

    public void checkReadAccess(Long coverId) {
        checkReadAccess(findCover(coverId));
    }

    private Cover findCover(Long coverId) {
        return coverRepository.findById(coverId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Кавер не найден: " + coverId
                        )
                );
    }
}