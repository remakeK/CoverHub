package com.group.cover_hub.common.service;

import com.group.cover_hub.common.exception.InvalidArgumentException;
import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.enums.SearchType;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PageService {
    private static final int MAX_TRACKS_SIZE = 100;
    private static final int MAX_COVERS_SIZE = 1024;
    private static final int MAX_COMMENTS_SIZE = 2048;

    public void validate(int page, int size, SearchType searchType) {
        if (page < 0) {
            throw new InvalidArgumentException(
                    "page",
                    "INVALID_PAGE",
                    "Номер страницы не может быть отрицательным"
            );
        }

        int maxSize = switch (searchType) {
            case TRACKS -> MAX_TRACKS_SIZE;
            case COVERS -> MAX_COVERS_SIZE;
            case COMMENTS -> MAX_COMMENTS_SIZE;
        };

        if (size < 1 || size > maxSize) {
            throw new InvalidArgumentException(
                    "size",
                    "INVALID_PAGE_SIZE",
                    "Размер страницы должен быть от 1 до " + maxSize
            );
        }
    }

    public <T> PageResponse<T> createResponse(int page, int size, List<T> content){
        int totalElements = content.size();

        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = (int) Math.min((long) page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<T> result =
                List.copyOf(content.subList(fromIndex, toIndex));

        return new PageResponse<>(
                result,
                page,
                size,
                totalElements,
                totalPages
        );
    }

    public <T> PageResponse<T> createResponse(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

}
