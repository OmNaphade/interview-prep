package com.interviewhub.util;

import com.interviewhub.dto.response.PageResponse;
import org.springframework.data.domain.Page;

public class PageResponseMapper {
    private PageResponseMapper() {}

    public static <T> PageResponse<T> toPageResponse(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
