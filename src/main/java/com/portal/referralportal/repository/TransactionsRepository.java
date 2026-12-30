package com.portal.referralportal.repository;

import com.portal.referralportal.model.Transactions;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionsRepository extends JpaRepository<Transactions, Long> {

    // FIND BY CANDIDATE + REQ
    @Query("""
        SELECT t FROM Transactions t 
        WHERE t.candidate.id = :candidateId 
        AND t.reqId = :reqId
    """)
    Transactions findByCandidateIdAndReqId(@Param("candidateId") Long candidateId,
                                           @Param("reqId") String reqId);


    // FIND BY CANDIDATE
    @Query("""
        SELECT t FROM Transactions t
        WHERE t.candidate.id = :candidateId
    """)
    Transactions findByCandidateId(@Param("candidateId") Long candidateId);


    // FIND ALL TRANSACTIONS BELONGING TO REFERRER (EMPLOYEE)
    @Query("""
        SELECT t FROM Transactions t
        JOIN t.candidate c
        WHERE c.referrerId = :employeeId
    """)
    List<Transactions> findByEmployeeId(@Param("employeeId") Long employeeId);


    // FIND LATEST PAID AMOUNT FOR EMPLOYEE
    @Query("""
        SELECT t.paidAmount
        FROM Transactions t
        WHERE t.lastTransactionDate IS NOT NULL
        AND t.lastTransactionDate = (
            SELECT MAX(t2.lastTransactionDate)
            FROM Transactions t2
            WHERE t2.candidate.id IN (
                SELECT c.id FROM Candidate c WHERE c.referrerId = :employeeId
            )
        )
    """)
    List<Double> findLatestPaidAmountByEmployeeId(
            @Param("employeeId") Long employeeId,
            Pageable pageable
    );



    // ORDERED TRANSACTION LIST FOR EMPLOYEE
    @Query("""
        SELECT t
        FROM Transactions t
        JOIN t.candidate c
        WHERE c.referrerId = :employeeId
        ORDER BY t.lastTransactionDate DESC
    """)
    List<Transactions> findAllByEmployeeIdOrderByTransactionDateDesc(@Param("employeeId") Long employeeId);

}
