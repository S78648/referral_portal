package com.portal.referralportal.service;

import com.portal.referralportal.dto.response.BalanceResponse;
import com.portal.referralportal.model.Transactions;
import com.portal.referralportal.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayoutServiceTest {

    @Mock private DailyPayoutAuditRepository dailyPayoutAuditRepository;
    @Mock private CandidateRepository candidateRepository;
    @Mock private ReferralOfferRepository referralOfferRepository;
    @Mock private MilestoneRepository milestoneRepository;
    @Mock private CandidateMilestoneRepository candidateMilestoneRepository;
    @Mock private JobDetailRepository jobDetailRepository;
    @Mock private TransactionsRepository transactionsRepository;
    @Mock private TransactionHistoryRepository transactionHistoryRepository;
    @Mock private ReferralOfferService referralOfferService;

    private PayoutService payoutService;

    @BeforeEach
    void setUp() {
        payoutService = new PayoutService(
                dailyPayoutAuditRepository,
                candidateRepository,
                referralOfferRepository,
                milestoneRepository,
                candidateMilestoneRepository,
                jobDetailRepository,
                transactionsRepository,
                transactionHistoryRepository,
                referralOfferService
        );
    }

    @Test
    void calculateEmployeeBalance_returnsZerosWhenNoTransactions() {
        when(transactionsRepository.findByEmployeeId(99L)).thenReturn(List.of());
        when(transactionsRepository.findAllByEmployeeIdOrderByTransactionDateDesc(99L)).thenReturn(List.of());

        BalanceResponse res = payoutService.calculateEmployeeBalance(99L);

        assertEquals(BigDecimal.ZERO, res.creditBalance());
        assertEquals(BigDecimal.ZERO, res.pendingBalance());
        assertEquals(BigDecimal.ZERO, res.totalRevenueBalance());
        assertEquals(BigDecimal.ZERO, res.lastTransaction());
    }

    @Test
    void calculateEmployeeBalance_aggregatesMultipleTransactions() {
        Transactions t1 = new Transactions();
        t1.setPaidAmount("500");
        t1.setDueAmount("250");
        t1.setTotalAmount("750");

        Transactions t2 = new Transactions();
        t2.setPaidAmount("300");
        t2.setDueAmount("0");
        t2.setTotalAmount("300");

        when(transactionsRepository.findByEmployeeId(1L)).thenReturn(List.of(t1, t2));
        when(transactionsRepository.findAllByEmployeeIdOrderByTransactionDateDesc(1L)).thenReturn(List.of(t2, t1));

        BalanceResponse res = payoutService.calculateEmployeeBalance(1L);

        assertEquals(new BigDecimal("800"), res.creditBalance());
        assertEquals(new BigDecimal("250"), res.pendingBalance());
        assertEquals(new BigDecimal("1050"), res.totalRevenueBalance());
        assertEquals(new BigDecimal("300"), res.lastTransaction());
    }

    @Test
    void calculateEmployeeBalance_throwsOnInvalidAmountFormat() {
        Transactions bad = new Transactions();
        bad.setPaidAmount("NOT_A_NUMBER");
        bad.setDueAmount("0");
        bad.setTotalAmount("0");

        when(transactionsRepository.findByEmployeeId(2L)).thenReturn(List.of(bad));

        assertThrows(IllegalArgumentException.class, () -> payoutService.calculateEmployeeBalance(2L));
    }
}
