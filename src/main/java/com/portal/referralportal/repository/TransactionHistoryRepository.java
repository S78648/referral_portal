package com.portal.referralportal.repository;

import com.portal.referralportal.model.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {
    List<TransactionHistory> findByTransaction_Candidate_IdOrderByCreatedDateDesc(Long candidateId);
}

