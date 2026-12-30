package com.portal.referralportal.repository;

import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.model.Recruiter;
import com.portal.referralportal.model.ReferralOffer;
import com.portal.referralportal.dto.response.ReferralOfferResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralOfferRepository extends JpaRepository<ReferralOffer, Long>, JpaSpecificationExecutor<ReferralOffer> {

    boolean existsByJobDetail(JobDetail jobDetail);

    ReferralOffer findByJobDetail(JobDetail jobDetail);

    // Using entity relationship instead of recruiterId
    List<ReferralOffer> findByRecruiterAndOfferTypeAndTypeAndIncentiveType(
            Recruiter recruiter, String offerType, String type, String incentiveType
    );

    // Dashboard top 5 regional offers by country, excluding NORMAL offers
    @Query("""
        SELECT ro
        FROM ReferralOffer ro
        JOIN ro.jobDetail j
        WHERE j.country = :country
          AND ro.offerType <> 'NORMAL'
        ORDER BY ro.amount DESC
    """)
    Page<ReferralOffer> findTop5ByCountry(@Param("country") String country, Pageable pageable);

    // Fetch all referral offers along with job details
    @Query("""
        SELECT new com.portal.referralportal.dto.response.ReferralOfferResponse(
            j.reqId, o.id, o.offerType,
            CASE
                WHEN LOWER(o.offerType) = 'normal' THEN 'normal'
                WHEN LOWER(o.offerType) = 'spot_on' THEN 'spot_on'
                ELSE 'milestone'
            END,
            o.createdDate, j.position, j.location, j.country, 
            j.jobMode, j.jobType, o.amount, '', null, o.startDate, o.endDate, 
            j.jobPositions, j.salaryMin, j.salaryMax
        )
        FROM ReferralOffer o
        JOIN o.jobDetail j
    """)
    List<ReferralOfferResponse> findAllReferralOffersWithJob();
}
