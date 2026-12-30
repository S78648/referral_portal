package com.portal.referralportal.repository.helper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Map;
import java.util.function.Function;

public interface DynamicSortHelper<T> {

    /**
     * Applies dynamic sorting to a JPA Specification-based query.
     * If sorting column belongs to root entity, it's handled in DB.
     * Otherwise, it can be handled manually (e.g., in-memory).
     */
    Specification<T> applySort(Specification<T> baseSpec, Pageable pageable);

    /**
     * Performs in-memory sorting on non-root fields after fetching.
     * This method should only be called if field does not exist in root entity.
     */
    <R> Page<R> applyInMemorySort(Page<R> page,
                                  Pageable pageable,
                                  Class<?> rootEntity,
                                  Map<String, Function<R, Comparable>> fieldExtractors);
}

