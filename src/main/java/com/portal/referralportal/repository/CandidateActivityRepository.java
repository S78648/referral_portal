package com.portal.referralportal.repository;

import com.portal.referralportal.model.CandidateActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidateActivityRepository extends JpaRepository<CandidateActivity, Long> {

    List<CandidateActivity> findByCandidate_IdOrderByEventTimeDesc(Long candidateId);
}
