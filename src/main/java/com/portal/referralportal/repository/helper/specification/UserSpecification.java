package com.portal.referralportal.repository.helper.specification;

import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static <T> Specification<T> hasStatus(String status) {
        return (root, query, cb) -> {
            if (status == null || status.isBlank()) return cb.conjunction();
            return cb.equal(cb.lower(root.get("status")), status.toLowerCase());
        };
    }

    public static <T> Specification<T> hasSearchValue(String searchValue) {
        return (root, query, cb) -> {
            if (searchValue == null || searchValue.isBlank()) return cb.conjunction();
            String pattern = "%" + searchValue.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern),
                    cb.like(cb.lower(root.get("status")), pattern)
            );
        };
    }
}

