package com.portal.referralportal.repository;


import com.portal.referralportal.dto.custom.Requisition;
import com.portal.referralportal.model.JobDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface JobDetailRepository extends JpaRepository<JobDetail, Long> {
    Page<JobDetail> findByReqId(String reqId, Pageable pageable);

    JobDetail findByReqId(String reqId);

    Page<JobDetail> findByLocation(String location, Pageable pageable);

    Page<JobDetail> findByReqIdAndLocation(String reqId, String location, Pageable pageable);
    List<JobDetail> findByReqIdIn(Set<String> reqIds);

    @Query("SELECT DISTINCT j.position FROM JobDetail j")
    List<String> findAllJobNames();

    @Query("SELECT DISTINCT new com.portal.referralportal.dto.custom.Requisition(j.reqId, j.position) FROM JobDetail j")
    List<Requisition> findAllReqIdsAndNames();

    @Query("""
    SELECT new com.portal.referralportal.dto.custom.Requisition(MIN(j.reqId), j.position)
    FROM JobDetail j
    GROUP BY j.position
    """)
    List<Requisition> findUniquePositionsWithAnyReqId();




    @Query("""
    SELECT j FROM JobDetail j
    WHERE  j.reqId NOT IN (Select r.reqId from ReferralOffer r)
      AND (:reqId IS NULL OR j.reqId = :reqId)
      AND (:location IS NULL OR j.country = :location)
      AND (
          :search IS NULL OR LOWER(j.country) LIKE LOWER(CONCAT('%', :search, '%'))
          OR LOWER(j.jobName) LIKE LOWER(CONCAT('%', :search, '%'))
          OR LOWER(j.position) LIKE LOWER(CONCAT('%', :search, '%'))
      )
    """)
    Page<JobDetail> searchJobs(@Param("reqId") String reqId,
                               @Param("location") String location,
                               @Param("search") String search,
                               Pageable pageable);


}

