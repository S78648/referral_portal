package com.portal.referralportal.repository;

import com.portal.referralportal.model.Employee;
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
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    Page<Employee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email, Pageable pageable);


    // EmployeeRepository
    @Query("SELECT e.country FROM Employee e WHERE e.id = :id")
    String findCountryById(@Param("id") Long id);

    // ---------- Top 3 employees ----------
    @Query(
            value = """
    WITH EmployeeStats AS (
        SELECT
            e.id,
            c.req_id AS "reqId",
            e.name AS "employeeName",
            e.email,
            e.country,
            e.total_referrals AS "referralsMade",
            e.total_hired AS "referralsHired",
            COALESCE(SUM(CAST(NULLIF(BTRIM(t.paid_amount), '') AS DECIMAL(18,2))), 0) AS "incentiveEarned"
        FROM Employee e
        LEFT JOIN Candidate c
            ON c.referrer_id = e.id
        LEFT JOIN Transactions t
            ON t.candidate_id = c.id
            AND c.status = 'COMPLETED'
        GROUP BY e.id, e.name, e.email, e.country, e.total_referrals, e.total_hired, c.req_id
    )
    SELECT
        ROW_NUMBER() OVER (ORDER BY "referralsHired" DESC) AS rank,
        "reqId",
        "employeeName",
        country,
        email,
        "referralsMade",
        "referralsHired",
        "incentiveEarned"
    FROM EmployeeStats
    ORDER BY "referralsHired" DESC
    LIMIT 3
    """,
            nativeQuery = true
    )
    List<Map<String, Object>> findTop3EmployeeRanking();



    @Query(
            value = """
        WITH EmployeeStats AS (
            SELECT
                e.id,
                c.req_id AS "reqId",
                e.name AS "employeeName",
                e.email,
                e.country,
                e.total_referrals AS "referralsMade",
                e.total_hired AS "referralsHired",
                COALESCE(SUM(CAST(NULLIF(BTRIM(t.paid_amount), '') AS DECIMAL(18,2))), 0) AS "incentiveEarned"
            FROM Employee e
            LEFT JOIN Candidate c
                ON c.referrer_id = e.id
                AND (CAST(:req_id AS VARCHAR) IS NULL OR c.req_id = CAST(:req_id AS VARCHAR))
                AND (CAST(:startDate AS TIMESTAMP) IS NULL OR c.created_date >= CAST(:startDate AS TIMESTAMP))
                AND (CAST(:endDate AS TIMESTAMP) IS NULL OR c.created_date <= CAST(:endDate AS TIMESTAMP))
            LEFT JOIN Transactions t
                ON t.candidate_id = c.id
                AND c.status = 'COMPLETED'
                AND (CAST(:startDate AS TIMESTAMP) IS NULL OR t.created_date >= CAST(:startDate AS TIMESTAMP))
                AND (CAST(:endDate AS TIMESTAMP) IS NULL OR t.created_date <= CAST(:endDate AS TIMESTAMP))
            WHERE (CAST(:country AS VARCHAR) IS NULL OR e.country = CAST(:country AS VARCHAR))
              AND (CAST(:searchValue AS VARCHAR) IS NULL
                   OR e.name ILIKE CAST(:searchValue AS VARCHAR)
                   OR e.email ILIKE CAST(:searchValue AS VARCHAR)
                   OR e.country ILIKE CAST(:searchValue AS VARCHAR)
              )
            GROUP BY e.id, e.name, e.email, e.country, e.total_referrals, e.total_hired, c.req_id
        )

        SELECT *,
               ROW_NUMBER() OVER (ORDER BY "referralsHired" DESC) AS rank
        FROM EmployeeStats
        ORDER BY
            CASE WHEN :sortBy = 'employeeName' AND :sortDir = 'ASC' THEN "employeeName" END ASC,
            CASE WHEN :sortBy = 'employeeName' AND :sortDir = 'DESC' THEN "employeeName" END DESC,
            CASE WHEN :sortBy = 'email' AND :sortDir = 'ASC' THEN email END ASC,
            CASE WHEN :sortBy = 'email' AND :sortDir = 'DESC' THEN email END DESC,
            CASE WHEN :sortBy = 'country' AND :sortDir = 'ASC' THEN country END ASC,
            CASE WHEN :sortBy = 'country' AND :sortDir = 'DESC' THEN country END DESC,
            CASE WHEN :sortBy = 'referralsMade' AND :sortDir = 'ASC' THEN "referralsMade" END ASC,
            CASE WHEN :sortBy = 'referralsMade' AND :sortDir = 'DESC' THEN "referralsMade" END DESC,
            CASE WHEN :sortBy = 'referralsHired' AND :sortDir = 'ASC' THEN "referralsHired" END ASC,
            CASE WHEN :sortBy = 'referralsHired' AND :sortDir = 'DESC' THEN "referralsHired" END DESC,
            CASE WHEN :sortBy = 'incentiveEarned' AND :sortDir = 'ASC' THEN "incentiveEarned" END ASC,
            CASE WHEN :sortBy = 'incentiveEarned' AND :sortDir = 'DESC' THEN "incentiveEarned" END DESC
        OFFSET :offset ROWS
        FETCH NEXT :pageSize ROWS ONLY
        """,
            nativeQuery = true
    )
    List<Map<String, Object>> findEmployeeRankingPaged(
            @Param("req_id") String reqId,
            @Param("country") String country,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("searchValue") String searchValue,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize,
            @Param("sortBy") String sortBy,
            @Param("sortDir") String sortDir
    );




    // ---------- Total count for pagination ----------
    @Query(
            value = """
        SELECT COUNT(*)
        FROM Employee e
        LEFT JOIN Candidate c
            ON c.referrer_id = e.id
            AND (CAST(:req_id AS VARCHAR) IS NULL OR c.req_id = CAST(:req_id AS VARCHAR))
            AND (CAST(:startDate AS TIMESTAMP) IS NULL OR c.created_date >= CAST(:startDate AS TIMESTAMP))
            AND (CAST(:endDate AS TIMESTAMP) IS NULL OR c.created_date <= CAST(:endDate AS TIMESTAMP))
        WHERE (CAST(:country AS VARCHAR) IS NULL OR e.country = CAST(:country AS VARCHAR))
          AND (CAST(:searchValue AS VARCHAR) IS NULL
                   OR e.name ILIKE CAST(:searchValue AS VARCHAR)
                   OR e.email ILIKE CAST(:searchValue AS VARCHAR)
          )
        """,
            nativeQuery = true
    )
    long countEmployeeRanking(
            @Param("req_id") String reqId,
            @Param("country") String country,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("searchValue") String searchValue
    );

}

