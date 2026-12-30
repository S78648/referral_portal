package com.portal.referralportal.repository.helper.impl;

import com.portal.referralportal.model.Candidate;
import com.portal.referralportal.repository.helper.DynamicSortHelper;
import com.portal.referralportal.util.DynamicSortUtil;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import jakarta.persistence.criteria.*;
import java.util.*;
import java.util.function.Function;

@Component
public class CandidateSortHelper implements DynamicSortHelper<Candidate> {

    @Override
    public Specification<Candidate> applySort(Specification<Candidate> baseSpec, Pageable pageable) {
        return (root, query, cb) -> {
            Predicate basePredicate =
                    baseSpec == null ? cb.conjunction() : baseSpec.toPredicate(root, query, cb);

            // If pageable contains sort info, apply only for root entity fields
            if (pageable.getSort().isSorted()) {
                List<Order> orders = new ArrayList<>();
                for (Sort.Order order : pageable.getSort()) {
                    if (hasField(root, order.getProperty())) {
                        Path<?> path = root.get(order.getProperty());
                        orders.add(order.isAscending() ? cb.asc(path) : cb.desc(path));
                    }
                }
                if (!orders.isEmpty()) query.orderBy(orders);
            } else {
                query.orderBy(cb.desc(root.get("dateReferred")));
            }

            return basePredicate;
        };
    }

    /**
     * For in-memory sorting (non-root fields like referrerName)
     */
    @Override
    public <R> Page<R> applyInMemorySort(Page<R> page,
                                         Pageable pageable,
                                         Class<?> rootEntity,
                                         Map<String, Function<R, Comparable>> fieldExtractors) {

        if (pageable.getSort().isUnsorted() || page.getContent().isEmpty()) return page;

        Sort.Order order = pageable.getSort().iterator().next();
        boolean ascending = order.isAscending();

        String sortField = order.getProperty();
        String entityField = DynamicSortUtil.resolveEntityField(rootEntity, sortField);

        // Perform in-memory sort ONLY if entity does NOT contain the field
        boolean isEntityField = entityField != null && hasField(rootEntity, entityField);

        if (isEntityField) return page; // DB handled it


        Function<R, Comparable> extractor = fieldExtractors.get(sortField);
        if (extractor == null) return page;

        List<R> sorted = new ArrayList<>(page.getContent());
        sorted.sort(buildComparator(extractor, ascending));


        return new PageImpl<>(sorted, pageable, page.getTotalElements());
    }

    // --- Helper methods ---
    private boolean hasField(Root<?> root, String fieldName) {
        try {
            root.get(fieldName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean hasField(Class<?> entityClass, String fieldName) {
        return Arrays.stream(entityClass.getDeclaredFields())
                .anyMatch(f -> f.getName().equalsIgnoreCase(fieldName));
    }

    /**
     * Returns a comparator for in-memory sorting on a derived field.
     *
     * @param extractor Function to extract the comparable value from DTO
     * @param ascending True if ascending, false if descending
     * @param <R>       DTO type
     * @return Comparator<R>
     */
    private <R> Comparator<R> buildComparator(Function<R, Comparable> extractor, boolean ascending) {
        Comparator<R> comparator = (r1, r2) -> {
            Comparable v1 = extractor.apply(r1);
            Comparable v2 = extractor.apply(r2);

            if (v1 == null && v2 == null) return 0;
            if (v1 == null) return 1;
            if (v2 == null) return -1;

            if (v1 instanceof String && v2 instanceof String) {
                return ((String) v1).compareToIgnoreCase((String) v2);
            }

            return v1.compareTo(v2);
        };

        return ascending ? comparator : comparator.reversed();
    }

}
