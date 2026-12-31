package com.portal.referralportal.controller;


import com.portal.referralportal.configuration.SecurityUtils;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.response.BalanceResponse;
import com.portal.referralportal.dto.response.CandidatePayoutResponse;
import com.portal.referralportal.model.DailyPayoutAudit;
import com.portal.referralportal.model.TransactionHistory;
import com.portal.referralportal.service.CandidateService;
import com.portal.referralportal.service.PayoutService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@RestController
@RequestMapping("/payouts")
@Validated
public class PayoutController {

    private final CandidateService candidateService;
    private final PayoutService payoutService;

    public PayoutController(CandidateService candidateService, PayoutService payoutService) {
        this.candidateService = candidateService;
        this.payoutService = payoutService;
    }

    // 🔹 GET:Balance
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/balance/{employeeId}")
    public ResponseEntity<BalanceResponse> getEmployeeBalance(@PathVariable Long employeeId) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        BalanceResponse balanceMap = payoutService.calculateEmployeeBalance(employeeId);
        return ResponseEntity.ok(balanceMap);
    }

    // 🔹 GET:filter of candidate status
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/details/{candidateId}")
    public ResponseEntity<Map<String, Object>> getCandidateStatusDetail(
              @PathVariable Long candidateId) {
        return ResponseEntity.ok(candidateService.getCandidateStatusDetail(candidateId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/history/{candidateId}")
    public ResponseEntity<List<TransactionHistory>> getTransactionHistory(@PathVariable Long candidateId) {
        return ResponseEntity.ok(payoutService.getTransactionHistoryForCandidate(candidateId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/audit")
    public ResponseEntity<List<DailyPayoutAudit>> getDailyPayoutAudits() {
        return ResponseEntity.ok(payoutService.getAllPayoutAudits());
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/candidates/{employeeId}")
    public ResponseEntity<PagedResponse<CandidatePayoutResponse>> getCandidateDetails(
            @PathVariable @NotNull @Positive Long employeeId,
            @RequestParam(required = false) String PayoutStatus,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String program,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
            @RequestParam(required = false,defaultValue = "0") int page,
            @RequestParam(required = false,defaultValue = "10") int size,
            @RequestParam(required = false,defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false,defaultValue = "false") boolean ascending
    ) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        PagedResponse<CandidatePayoutResponse> response = candidateService.getCandidatesWithDetails(employeeId,
                PayoutStatus, location, search,program, startDate, endDate,page, size, sortBy, ascending
        );

        return ResponseEntity.ok(response);
    }






}
