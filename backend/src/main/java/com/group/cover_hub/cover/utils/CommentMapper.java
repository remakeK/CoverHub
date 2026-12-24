package com.group.cover_hub.cover.utils;

import com.group.cover_hub.common.model.entity.Comment;
import com.group.cover_hub.cover.dto.response.CommentResponse;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {
    public CommentResponse toCommentResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getCover().getId(),
                comment.getUser().getId(),
                comment.getText(),
                comment.getCreatedAt()
        );
    }
}
