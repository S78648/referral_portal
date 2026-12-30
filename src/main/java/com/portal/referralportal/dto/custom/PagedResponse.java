package com.portal.referralportal.dto.custom;

import java.util.List;

public record PagedResponse<T>(
        List<T> content,
        int currentPage,
        int totalPages,
        long totalElements,
        String sortBy,
        String sortDirection
) {}
