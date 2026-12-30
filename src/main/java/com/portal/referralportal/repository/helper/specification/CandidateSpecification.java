package com.portal.referralportal.repository.helper.specification;

import com.portal.referralportal.enums.CandidateStatus;
import com.portal.referralportal.model.Candidate;
import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.model.ReferralOffer;
import com.portal.referralportal.model.Transactions;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CandidateSpecification {

    public static Specification<Candidate> withFilters(
            String status,          // stage / employmentStatus
            String country,         // candidate location
            String position,        // job position filter
            String searchValue,     // search by name, email, position, country
            Date startDate,         // lastTransactionDate start
            Date endDate,           // lastTransactionDate end
            Long referrerId,        // employeeId
            String program,
            String stage,
            Date referredDate,
            Double amount,
            String creditStatus,
            Date creditDate,
            String type
    ) {
        return (Root<Candidate> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {

            Predicate predicate = cb.conjunction(); // start with true

            // 1️⃣ Filter by stage / employmentStatus
            if (status != null && !status.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            }
            if (stage != null && !stage.isEmpty()) {
                String normalizedStage = stage.replace("_", " ").toLowerCase();

                predicate = cb.and(
                        predicate,
                        cb.equal(cb.lower(root.get("stage")), normalizedStage)
                );
            }


            // 2️⃣ Filter by country
            if (country != null && !country.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("location"), country));
            }

            // 3️⃣ Filter by searchValue (name, email, position, country)
            if (searchValue != null && !searchValue.isEmpty()) {
                String pattern = "%" + searchValue.toLowerCase() + "%";

                // Subquery to filter by position (JobDetail)
                assert query != null;
                Subquery<String> jobSubquery = query.subquery(String.class);
                Root<JobDetail> jobRoot = jobSubquery.from(JobDetail.class);
                jobSubquery.select(jobRoot.get("reqId"))
                        .where(cb.like(cb.lower(jobRoot.get("position")), pattern));

                Predicate namePredicate = cb.like(cb.lower(root.get("name")), pattern);
                Predicate emailPredicate = cb.like(cb.lower(root.get("email")), pattern);
                Predicate countryPredicate = cb.like(cb.lower(root.get("location")), pattern);

                predicate = cb.and(predicate,
                        cb.or(namePredicate, emailPredicate, countryPredicate, root.get("reqId").in(jobSubquery))
                );
            }

            // 4️⃣ Filter by lastTransactionDate (startDate and endDate)
            if (startDate != null || endDate != null) {
                assert query != null;
                Subquery<Long> txSubquery = query.subquery(Long.class);
                Root<Transactions> txRoot = txSubquery.from(Transactions.class);
                txSubquery.select(txRoot.get("candidateId"));

                List<Predicate> txPredicates = new ArrayList<>();
                if (startDate != null) {
                    txPredicates.add(cb.greaterThanOrEqualTo(txRoot.get("lastTransactionDate"), startDate));
                }
                if (endDate != null) {
                    txPredicates.add(cb.lessThanOrEqualTo(txRoot.get("lastTransactionDate"), endDate));
                }

                txSubquery.where(cb.and(txPredicates.toArray(new Predicate[0])));
                predicate = cb.and(predicate, root.get("id").in(txSubquery));
            }

            if (referredDate != null) {
                predicate = cb.and(predicate, cb.equal(root.get("dateReferred"), referredDate));
            }

            // 5️⃣ Filter by referrerId (employeeId)
            if (referrerId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("referrerId"), referrerId));
            }

            // 6️⃣ Program filter via ReferralOffer.type
            if (program != null && !program.isEmpty()) {
                assert query != null;
                Subquery<String> offerSubquery = query.subquery(String.class);
                Root<ReferralOffer> offerRoot = offerSubquery.from(ReferralOffer.class);
                offerSubquery.select(offerRoot.get("reqId"))
                        .where(cb.equal(cb.lower(offerRoot.get("type")), program.toLowerCase()));

                predicate = cb.and(predicate, root.get("reqId").in(offerSubquery));
            }


            if (type!=null && type.equalsIgnoreCase("PROMOTIONAL")) {
                Subquery<String> offerSubquery = query.subquery(String.class);
                Root<ReferralOffer> offerRoot = offerSubquery.from(ReferralOffer.class);
                // Fetch both SPOT_ON and MILESTONE for promotional
                offerSubquery.select(offerRoot.get("reqId"))
                        .where(offerRoot.get("type").in("SPOT_ON", "MILESTONE"));

                predicate = cb.and(predicate, root.get("reqId").in(offerSubquery));
            }


            if (amount != null && amount != 0) {
                assert query != null;
                Subquery<String> offerSubquery = query.subquery(String.class);
                Root<ReferralOffer> offerRoot = offerSubquery.from(ReferralOffer.class);
                offerSubquery.select(offerRoot.get("reqId"))
                        .where(cb.equal(offerRoot.get("amount"), amount));

                predicate = cb.and(predicate, root.get("reqId").in(offerSubquery));
            }

            // 7️⃣ Filter by position (JobDetail)
            if (position != null && !position.isEmpty()) {
                String normalizedPosition = position.replace("_", " ").toLowerCase();

                assert query != null;
                Subquery<String> jobSubquery = query.subquery(String.class);
                Root<JobDetail> jobRoot = jobSubquery.from(JobDetail.class);

                jobSubquery.select(jobRoot.get("reqId"))
                        .where(
                                cb.equal(
                                        cb.lower(jobRoot.get("position")),
                                        normalizedPosition
                                )
                        );

                predicate = cb.and(predicate, root.get("reqId").in(jobSubquery));
            }


            if(creditDate != null){
                assert query != null;
                Subquery<Long> txSubquery = query.subquery(Long.class);
                Root<Transactions> txRoot = txSubquery.from(Transactions.class);
                txSubquery.select(txRoot.get("candidateId"))
                        .where(cb.equal(txRoot.get("lastTransactionDate"),creditDate));

            }

            if (creditStatus != null) {
                assert query != null;
                Subquery<Long> txSubquery = query.subquery(Long.class);
                Root<Transactions> txRoot = txSubquery.from(Transactions.class);
                txSubquery.select(txRoot.get("candidateId"));

                Predicate statusPredicate = null;

                if (CandidateStatus.PENDING.name().equalsIgnoreCase(creditStatus)) {
                    statusPredicate = cb.or(
                            cb.isNull(txRoot.get("lastTransactionDate")),
                            cb.notEqual(txRoot.get("paidAmount"), txRoot.get("totalAmount"))
                    );
                } else if (CandidateStatus.CREDITED.name().equalsIgnoreCase(creditStatus)) {
                    statusPredicate = cb.and(
                            cb.isNotNull(txRoot.get("lastTransactionDate")),
                            cb.equal(txRoot.get("paidAmount"), txRoot.get("totalAmount"))
                    );
                }

                if (statusPredicate != null) {
                    txSubquery.where(statusPredicate);
                    predicate = cb.and(predicate, root.get("id").in(txSubquery));
                }
            }


            return predicate;
        };
    }


}
