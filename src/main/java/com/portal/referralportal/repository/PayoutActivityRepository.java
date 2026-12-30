package com.portal.referralportal.repository;

import com.portal.referralportal.model.PayoutActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PayoutActivityRepository extends JpaRepository<PayoutActivity, Long> {
}

