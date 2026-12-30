package com.portal.referralportal.repository;

import com.portal.referralportal.model.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findByReferralOffer_IdOrderByStageOrderAsc(Long referralOfferId);

    Milestone findByReferralOffer_IdAndStageNameIgnoreCase(Long referralOfferId,String stageName);

}