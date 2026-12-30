package com.portal.referralportal.repository;

import com.portal.referralportal.model.CandidateMilestone;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface CandidateMilestoneRepository
        extends JpaRepository<CandidateMilestone, Long> {

    // EXISTS
    boolean existsByCandidate_IdAndMilestone_Id(Long candidateId, Long milestoneId);

    // FIND ONE
    CandidateMilestone findByCandidate_IdAndMilestone_Id(Long candidateId,
                                                         Long milestoneId);

    // FIND ALL BY CANDIDATE
    List<CandidateMilestone> findByCandidate_Id(Long candidateId);

    /**
     * Find first incomplete milestone stage name for a candidate
     */
    @Query("""
        SELECT m.stageName
        FROM Milestone m
        LEFT JOIN CandidateMilestone cm
            ON m.id = cm.milestone.id
           AND cm.candidate.id = :candidateId
        WHERE m.referralOffer.id = :offerId
          AND (cm.status IS NULL OR cm.status <> 'COMPLETED')
        ORDER BY m.stageOrder ASC
    """)
    List<String> findFirstIncompleteStageName(@Param("offerId") Long offerId,
                                              @Param("candidateId") Long candidateId,
                                              Pageable pageable);
}
