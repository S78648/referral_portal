package com.portal.referralportal.repository;

import com.portal.referralportal.model.DailyPayoutAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DailyPayoutAuditRepository extends JpaRepository<DailyPayoutAudit, Long> {
    DailyPayoutAudit findByCandidateIdAndReqId(Long candidateId,String reqId);
}

