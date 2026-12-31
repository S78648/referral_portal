package com.portal.referralportal.repository;

import com.portal.referralportal.model.CandidateJourneyStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface CandidateJourneyStageRepository extends JpaRepository<CandidateJourneyStage, Long> {

    List<CandidateJourneyStage> findByCandidate_IdOrderByStageOrderAsc(Long candidateId);

    Optional<CandidateJourneyStage> findByCandidate_IdAndStageNameIgnoreCase(Long candidateId, String stageName);

    boolean existsByCandidate_Id(Long candidateId);

    @Query(value = """
        SELECT
            s.stage_name AS stage,
            s.stage_order AS stage_order,
            COUNT(DISTINCT s.candidate_id) AS count
        FROM candidate_journey_stage s
        JOIN Candidate c ON c.id = s.candidate_id
        WHERE s.status = 'Completed'
          AND (CAST(:reqId AS VARCHAR) IS NULL OR c.req_id = CAST(:reqId AS VARCHAR))
          AND (CAST(:location AS VARCHAR) IS NULL OR c.location = CAST(:location AS VARCHAR))
          AND (CAST(:startDate AS DATE) IS NULL OR c.date_referred >= CAST(:startDate AS DATE))
          AND (CAST(:endDate AS DATE) IS NULL OR c.date_referred <= CAST(:endDate AS DATE))
        GROUP BY s.stage_name, s.stage_order
        ORDER BY s.stage_order
        """, nativeQuery = true)
    List<Map<String, Object>> countCompletedByStage(
            @Param("reqId") String reqId,
            @Param("location") String location,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );
}
