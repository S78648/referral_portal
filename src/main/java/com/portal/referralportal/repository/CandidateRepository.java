package com.portal.referralportal.repository;

import com.portal.referralportal.dto.response.CandidateDetailResponse;
import com.portal.referralportal.model.Candidate;
import com.portal.referralportal.dto.response.CandidateDashboardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long>,
        JpaSpecificationExecutor<Candidate> {
    List<Candidate> findTop3ByReferrerIdAndAppliedTrueOrderByDateReferredDesc(Long referrerId);

    Candidate findByEmailAndJobDetail_ReqId(String email, String reqId);
    Candidate findByIdAndJobDetail_ReqIdAndApplied(Long id, String reqId, boolean applied);

    @Query("Select DISTINCT c.stage from Candidate c ")
    List<String> findAllStages();

    @Query("SELECT DISTINCT c.location FROM Candidate c where c.location is not null")
    List<String> findAllLocations();

    List<Candidate> findByReferrerIdAndAppliedTrue(Long ReferrerId);

    Candidate findByIdAndAppliedTrue(Long id);

    List<Candidate> findTopByAppliedTrueOrderByDateReferredDesc();

    @Query("SELECT COUNT(c) FROM Candidate c WHERE c.jobDetail.reqId = :reqId")
    Long countByReqId(@Param("reqId") String reqId);

    @Query("""
    SELECT new com.portal.referralportal.dto.response.CandidateDetailResponse(
        c.id,
        c.name,
        c.email,
        j.position,
        o.offerType,
        o.type,
        t.dueAmount,
        t.paidAmount,
        (
            SELECT MAX(t2.lastTransactionDate)
            FROM Transactions t2
            WHERE t2.candidate.id = c.id
              AND t2.paidAmount = t2.totalAmount
        ),
        c.phoneNumber,
        c.status,
        e.name
    )
    FROM Candidate c
    LEFT JOIN ReferralOffer o ON o.jobDetail.reqId = c.jobDetail.reqId
    LEFT JOIN Transactions t ON t.candidate.id = c.id
    LEFT JOIN JobDetail j ON j.reqId = c.jobDetail.reqId
    LEFT JOIN Employee e ON e.id = c.referrerId
    WHERE c.id = :candidateId
    """)
    CandidateDetailResponse getCandidateDetails(@Param("candidateId") Long candidateId);



    @Query("""
    SELECT new com.portal.referralportal.dto.response.CandidateDashboardResponse(
        j.reqId,
        o.id ,
        c.id ,
        c.name,
        c.email,
        j.position,
        c.dateReferred,
        o.amount,
        c.phoneNumber,
        c.location,
        c.stage,
        c.status,
        ""
    )
    FROM Candidate c
    JOIN ReferralOffer o ON o.reqId = c.jobDetail.reqId
    JOIN JobDetail j ON j.reqId = c.jobDetail.reqId
    WHERE c.referrerId = :referrerId
      AND c.applied = true
""")
    Page<CandidateDashboardResponse> findLastFiveCandidatesByEmployee(
            @Param("referrerId") Long referrerId,
            Pageable pageable
    );


    @Query("""
    SELECT new com.portal.referralportal.dto.response.CandidateDashboardResponse(
        j.reqId,
        o.id ,
        c.id ,
        c.name,
        c.email,
        j.position,
        c.dateReferred,
        o.amount,
        c.phoneNumber,
        c.location,
        c.stage,
        c.status,
        e.name
        
    )
    FROM Candidate c
    JOIN ReferralOffer o ON o.reqId = c.jobDetail.reqId
    JOIN JobDetail j ON j.reqId = c.jobDetail.reqId
    LEFT JOIN Employee e on e.id = c.referrerId
    WHERE o.id = :offerId
      AND c.applied = true
      AND (:reqId IS NULL OR c.jobDetail.reqId = :reqId)
      AND (:location IS NULL or c.location = :location)
      AND (:searchValue IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :searchValue, '%')) OR LOWER(c.email) LIKE LOWER(CONCAT('%', :searchValue, '%')))
""")
    Page<CandidateDashboardResponse> getCandidatesByOffer(
            @Param("offerId") Long offerId,
            @Param("reqId") String reqId,
            @Param("location") String location,
            @Param("searchValue") String searchValue,
            Pageable pageable
    );



    @Query(value = """
        SELECT
            date_referred,
            COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) AS completed,
            COUNT(CASE WHEN status = 'PENDING' THEN 1 END) AS pending,
            COUNT(CASE WHEN status = 'REJECTED' THEN 1 END) AS rejected,
            COUNT(*) AS total
        FROM
            candidate
        WHERE
            applied = true
            AND referrer_id = :employeeId
            AND (CAST(:startDate AS DATE) IS NULL OR CAST(:endDate AS DATE) IS NULL
                 OR (date_referred BETWEEN CAST(:startDate AS DATE) AND CAST(:endDate AS DATE)))
        GROUP BY
            date_referred
        ORDER BY
            date_referred
    """, nativeQuery = true)
   List<Map<String,Object>> getReferralsByDate(@Param("employeeId") Long employeeId,
                                            @Param("startDate") Date startDate,
                                            @Param("endDate") Date endDate);


    @Query(value = """
        SELECT
            c.date_referred,
            SUM(CAST(NULLIF(BTRIM(t.total_amount), '') AS DECIMAL(18,2))) AS overall_amount,
            SUM(CAST(NULLIF(BTRIM(t.paid_amount), '') AS DECIMAL(18,2))) AS credit_amount,
            SUM(CAST(NULLIF(BTRIM(t.due_amount), '') AS DECIMAL(18,2))) AS pending_amount,
            SUM(CAST(NULLIF(BTRIM(t.total_amount), '') AS DECIMAL(18,2))) - SUM(CAST(NULLIF(BTRIM(t.paid_amount), '') AS DECIMAL(18,2))) AS potential_earning
        FROM
            candidate c
        JOIN
            transactions t
            ON c.id = t.candidate_id
        WHERE
            c.referrer_id = :employeeId
            AND (CAST(:startDate AS DATE) IS NULL OR CAST(:endDate AS DATE) IS NULL
                 OR (c.date_referred BETWEEN CAST(:startDate AS DATE) AND CAST(:endDate AS DATE)))
        GROUP BY
            c.date_referred
        ORDER BY
            c.date_referred
        """, nativeQuery = true)
    List<Map<String,Object>> getReferralEarningsByDate(
            @Param("employeeId") Long employeeId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );


    @Query(value = """
        SELECT
            date_referred,
            COUNT(*) AS total_applied
        FROM
            candidate
        WHERE
            applied = true
            AND (CAST(:reqId AS VARCHAR) IS NULL OR req_id = CAST(:reqId AS VARCHAR))
            AND (CAST(:location AS VARCHAR) IS NULL OR location = CAST(:location AS VARCHAR))
            AND (CAST(:startDate AS DATE) IS NULL OR CAST(:endDate AS DATE) IS NULL
                 OR (date_referred BETWEEN CAST(:startDate AS DATE) AND CAST(:endDate AS DATE)))
        GROUP BY
            date_referred
        ORDER BY
            date_referred
        """, nativeQuery = true)
    List<Map<String,Object>> getCandidatesAppliedPerDayForRecruiter(
            @Param("reqId") String reqId,
            @Param("location") String location,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );


    @Query(value = """
        SELECT
            SUM(CASE WHEN ro.type = :type THEN 1 ELSE 0 END) AS type_candidates,
            ROUND(
                SUM(CASE WHEN ro.type = :type THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(c.id), 0),
                2
            ) AS type_percentage,
            SUM(CASE WHEN c.status = 'COMPLETED' AND ro.type = :type THEN 1 ELSE 0 END) AS hired_candidates,
            ROUND(
                SUM(CASE WHEN c.status = 'COMPLETED' AND ro.type = :type THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(c.id), 0),
                2
            ) AS hired_percentage,
            SUM(CASE WHEN ro.type = :type THEN ro.amount ELSE 0 END) AS total_referral_amount,
            SUM(CASE WHEN ro.type = :type THEN CAST(NULLIF(BTRIM(t.due_amount), '') AS DECIMAL(18,2)) ELSE 0 END) AS pending_amount,
            ROUND(
                SUM(CASE WHEN c.status = 'COMPLETED' AND ro.type = :type THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(c.id), 0),
                2
            ) AS total_percentage
        FROM Candidate c
        JOIN ReferralOffer ro ON ro.req_id = c.req_id
        LEFT JOIN Transactions t ON t.candidate_id = c.id
        LEFT JOIN jobDetail j ON j.req_id = c.req_id
        WHERE (CAST(:location AS VARCHAR) IS NULL OR c.location = CAST(:location AS VARCHAR))
          AND (CAST(:position AS VARCHAR) IS NULL OR j.job_name = CAST(:position AS VARCHAR))
          AND (CAST(:startDate AS DATE) IS NULL OR CAST(:endDate AS DATE) IS NULL
               OR (c.date_referred BETWEEN CAST(:startDate AS DATE) AND CAST(:endDate AS DATE)))
        """, nativeQuery = true)
    Map<String, Object> getReferralSummary(
            @Param("type") String type,
            @Param("location") String location,
            @Param("position") String position,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    @Query(value = """
        SELECT
            COUNT(*) AS total_referrals,
            COUNT(CASE WHEN c.applied = true THEN 1 END) AS total_applied
        FROM Candidate c
        WHERE (CAST(:reqId AS VARCHAR) IS NULL OR c.req_id = CAST(:reqId AS VARCHAR))
          AND (CAST(:location AS VARCHAR) IS NULL OR c.location = CAST(:location AS VARCHAR))
          AND (CAST(:startDate AS DATE) IS NULL OR c.date_referred >= CAST(:startDate AS DATE))
          AND (CAST(:endDate AS DATE) IS NULL OR c.date_referred <= CAST(:endDate AS DATE))
        """, nativeQuery = true)
    Map<String, Object> countFunnelTotals(
            @Param("reqId") String reqId,
            @Param("location") String location,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

}

