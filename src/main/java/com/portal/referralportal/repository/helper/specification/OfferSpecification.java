package com.portal.referralportal.repository.helper.specification;

import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.model.ReferralOffer;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

public class OfferSpecification {

    public static Specification<ReferralOffer> withFilters(
            String offerType,
            String location,
            String position,
            String program,
            String amountOption,
            Date startDate,
            Date endDate,
            String search
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // --- Offer Type Filter ---
            if (offerType != null && !offerType.isBlank() && !"all".equalsIgnoreCase(offerType)) {
                predicates.add(cb.equal(cb.upper(root.get("offerType")), offerType.toUpperCase()));
            }

            // --- Job Filters (Location, Position, Search) ---
            boolean useJobFilters = (location != null || position != null || (search != null && !search.isEmpty()));
            if (useJobFilters) {
                Subquery<String> jobSubquery = query.subquery(String.class);
                Root<JobDetail> jobRoot = jobSubquery.from(JobDetail.class);
                jobSubquery.select(jobRoot.get("reqId"));

                List<Predicate> jobPredicates = new ArrayList<>();

                if (location != null)
                    jobPredicates.add(cb.equal(jobRoot.get("country"), location));

                if (position != null)
                    jobPredicates.add(cb.equal(jobRoot.get("position"), position));

                if (search != null && !search.isEmpty()) {
                    String pattern = "%" + search.toLowerCase() + "%";
                    jobPredicates.add(cb.or(
                            cb.like(cb.lower(jobRoot.get("position")), pattern),
                            cb.like(cb.lower(jobRoot.get("country")), pattern)
                    ));
                }

                jobSubquery.where(cb.and(jobPredicates.toArray(new Predicate[0])));
                predicates.add(root.get("reqId").in(jobSubquery));
            }

            // --- Program Filter (only for promotional offers) ---
            if (program != null && !program.isBlank()) {
                Predicate promoFilter = cb.and(
                        cb.equal(cb.upper(root.get("offerType")), "PROMOTIONAL"),
                        cb.equal(cb.lower(root.get("type")), program.toLowerCase()) // SPOT_ON / MILESTONE
                );
                predicates.add(promoFilter);
            }

            // --- Amount Option: No Referral Fee ---
            if ("no_referral_fee".equalsIgnoreCase(amountOption)) {
                predicates.add(cb.equal(root.get("amount"), 0));
            }

            // --- Date Filters ---
            if (startDate != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdDate"), startDate));
            if (endDate != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("createdDate"), endDate));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}

