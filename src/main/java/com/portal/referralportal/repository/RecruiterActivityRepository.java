package com.portal.referralportal.repository;

import com.portal.referralportal.model.RecruiterActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecruiterActivityRepository extends JpaRepository<RecruiterActivity, Long> {
}

