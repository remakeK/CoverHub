package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.entity.Comment;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.enums.SearchType;
import com.group.cover_hub.common.repository.CommentRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import com.group.cover_hub.common.service.PageService;
import com.group.cover_hub.cover.dto.response.CommentResponse;
import com.group.cover_hub.cover.utils.CommentMapper;
import com.group.cover_hub.security.service.CommentAccessService;
import com.group.cover_hub.security.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository comments;
    private final CommentMapper commentMapper;
    private final CommentAccessService commentAccessService;
    private final CrudLookupService crudLookupService;
    private final CoverStatusService status;
    private final CurrentUserService currentUser;
    private final PageService pages;

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> list(Long coverId, int page, int size) {
        pages.validate(page, size, SearchType.COMMENTS);
        status.checkIfPublished(crudLookupService.findCover(coverId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt", "id").descending());
        return pages.createResponse(comments.findAllByCover_Id(coverId, pageable)
                .map(commentMapper::toCommentResponse));
    }

    @Transactional
    public CommentResponse create(Long coverId, String text) {
        Cover cover = crudLookupService.findCoverForUpdate(coverId);
        status.checkIfPublished(cover);
        Comment comment = new Comment();
        comment.setCover(cover);
        comment.setUser(currentUser.getCurrentUser());
        comment.setText(text.strip());
        comment.setCreatedAt(LocalDateTime.now());
        return commentMapper.toCommentResponse(comments.save(comment));
    }

    @Transactional
    public CommentResponse edit(Long coverId, Long commentId, String text) {
        Comment comment = crudLookupService.findComment(coverId, commentId);
        commentAccessService.checkOwnership(comment);
        status.checkIfPublished(comment.getCover());
        comment.setText(text.strip());
        return commentMapper.toCommentResponse(comment);
    }

    @Transactional
    public void delete(Long coverId, Long commentId) {
        Comment comment = crudLookupService.findComment(coverId, commentId);
        commentAccessService.checkOwnershipOrAdmin(comment);
        status.checkIfPublished(comment.getCover());
        comments.delete(comment);
    }
}
