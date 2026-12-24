package com.group.cover_hub.cover.controller;

import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.cover.dto.request.CommentRequest;
import com.group.cover_hub.cover.dto.response.CommentResponse;
import com.group.cover_hub.cover.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/covers/{coverId}/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService comments;

    @GetMapping
    public PageResponse<CommentResponse> list(@PathVariable Long coverId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return comments.list(coverId, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable Long coverId, @Valid @RequestBody CommentRequest request) {
        return comments.create(coverId, request.text());
    }

    @PatchMapping("/{commentId}")
    public CommentResponse edit(@PathVariable Long coverId, @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request) {
        return comments.edit(coverId, commentId, request.text());
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long coverId, @PathVariable Long commentId) {
        comments.delete(coverId, commentId);
    }
}
