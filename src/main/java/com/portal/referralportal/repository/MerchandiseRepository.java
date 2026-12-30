package com.portal.referralportal.repository;

import com.portal.referralportal.model.Merchandise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchandiseRepository extends JpaRepository<Merchandise, Long> { }

