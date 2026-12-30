package com.portal.referralportal.repository.helper.specification;


import com.portal.referralportal.model.Candidate;
import com.portal.referralportal.model.Employee;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;


public class EmployeeSpecification {

    public static Specification<Employee> withFilters(
            String searchValue,
            String payoutStatus,
            Date fromDate,
            Date toDate,
            String reqId,
            String location
    ) {
        return (Root<Employee> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {

            Predicate predicate = cb.conjunction(); // start with true

            // 🔹 Filter by searchValue (name, email, or country)
            if (searchValue != null && !searchValue.isEmpty()) {
                String likeValue = "%" + searchValue.toLowerCase() + "%";
                Predicate namePredicate = cb.like(cb.lower(root.get("name")), likeValue);
                Predicate emailPredicate = cb.like(cb.lower(root.get("email")), likeValue);
                Predicate countryPredicate = cb.like(cb.lower(root.get("country")), likeValue);
                predicate = cb.and(predicate, cb.or(namePredicate, emailPredicate, countryPredicate));
            }

            // 🔹 Payout status filter (use Employee.payout and Employee.pendingPayout)
            if (payoutStatus != null && !payoutStatus.isEmpty()) {
                Expression<Number> payout = root.get("payout");
                Expression<Number> pendingPayout = root.get("pendingPayout");

                if ("credited".equalsIgnoreCase(payoutStatus)) {
                    // fully credited: payout == pendingPayout
                    predicate = cb.and(predicate, cb.equal(payout, pendingPayout));
                } else if ("pending".equalsIgnoreCase(payoutStatus)) {
                    // still pending: payout != pendingPayout
                    predicate = cb.and(predicate, cb.notEqual(payout, pendingPayout));
                }
            }
            // 🔹 Filter by Employee.createdDate instead of Transactions table
//            if (filterDate != null) {
//                predicate = cb.and(predicate, cb.equal(root.get("createdDate"), filterDate));
//            }

            // 🔹 Filter by location (country)
            if (location != null && !location.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(cb.lower(root.get("country")), location.toLowerCase()));
            }

            // 🔹 Filter by reqId manually via subquery
            if (reqId != null && !reqId.isEmpty()) {
                assert query != null;
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<Candidate> candidateRoot = subquery.from(Candidate.class);
                subquery.select(candidateRoot.get("referrerId"))
                        .where(cb.equal(candidateRoot.get("reqId"), reqId));

                predicate = cb.and(predicate, cb.in(root.get("id")).value(subquery));
            }

            // --- Date range filter (replaces single equal filterDate) ---
            if (fromDate != null || toDate != null) {
                Path<Date> createdDatePath = root.get("createdDate");
                if (fromDate != null && toDate != null) {
                    predicate = cb.and(predicate,
                            cb.greaterThanOrEqualTo(createdDatePath, fromDate),
                            cb.lessThan(createdDatePath, toDate)); // exclusive top bound
                } else if (fromDate != null) {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(createdDatePath, fromDate));
                } else {
                    predicate = cb.and(predicate, cb.lessThan(createdDatePath, toDate));
                }
            }

           return predicate;
        };
    }
}
