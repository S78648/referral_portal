package com.portal.referralportal.repository.helper.impl;

import com.portal.referralportal.model.Employee;
import com.portal.referralportal.repository.helper.DynamicSortHelper;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;

@Component
public class EmployeeSortHelper implements DynamicSortHelper<Employee> {

    @Override
    public Specification<Employee> applySort(Specification<Employee> baseSpec, Pageable pageable) {
        return (root, query, cb) -> {
            Predicate basePredicate = baseSpec == null ? cb.conjunction() : baseSpec.toPredicate(root, query, cb);

            if (pageable.getSort().isSorted()) {
                List<Order> orders = new ArrayList<>();
                for (Sort.Order order : pageable.getSort()) {
                    if (hasField(root, order.getProperty())) {
                        Path<?> path = resolveSortPath(root, order.getProperty());
                        orders.add(order.isAscending() ? cb.asc(path) : cb.desc(path));
                    }
                }
                if (!orders.isEmpty()) query.orderBy(orders);
            } else {
                query.orderBy(cb.desc(root.get("createdDate")));
            }

            return basePredicate;
        };
    }

    /**
     * In-memory sorting for derived/computed fields
     */
    @Override
    public <R> Page<R> applyInMemorySort(Page<R> page,
                                         Pageable pageable,
                                         Class<?> rootEntity,
                                         Map<String, Function<R, Comparable>> fieldExtractors) {

        if (pageable.getSort().isUnsorted() || page.getContent().isEmpty()) return page;

        Sort.Order order = pageable.getSort().iterator().next();
        String sortField = order.getProperty();
        boolean ascending = order.isAscending();

        // Skip in-memory sort if entity has this field (DB handled)
        if (hasField(rootEntity, sortField)) return page;

        Function<R, Comparable> extractor = fieldExtractors.get(sortField);
        if (extractor == null) return page;

        List<R> sorted = new ArrayList<>(page.getContent());

        // Case-insensitive, nulls-last, generic comparator
        sorted.sort(buildComparator(extractor, ascending));

        return new PageImpl<>(sorted, pageable, page.getTotalElements());
    }

    // --- Generic comparator for any derived field ---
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

    // --- Resolve known DB fields dynamically ---
    private Path<?> resolveSortPath(Root<Employee> root, String sortBy) {
        try {
            return root.get(sortBy); // dynamic for any entity field
        } catch (IllegalArgumentException e) {
            return root.get("id"); // fallback if unknown
        }
    }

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
}

