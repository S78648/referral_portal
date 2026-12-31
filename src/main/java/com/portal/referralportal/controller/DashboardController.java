package com.portal.referralportal.controller;

import com.portal.referralportal.configuration.SecurityUtils;
import com.portal.referralportal.dto.custom.CandidateApplied;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.response.*;
import com.portal.referralportal.service.CandidateService;
import com.portal.referralportal.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
@Validated
public class DashboardController {

    private final DashboardService dashboardService;

    private final CandidateService candidateService;

    public DashboardController(DashboardService dashboardService, CandidateService candidateService) {
        this.dashboardService = dashboardService;
        this.candidateService = candidateService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/offers/v2/{id}")
    public ResponseEntity<PagedResponse<ReferralOfferResponse>> getReferralOffers(
            @PathVariable @NotNull @Positive Long id,
            @RequestParam(required = false, defaultValue = "employee") String role,
            @RequestParam(required = false, defaultValue = "false") boolean dashboard,
            @RequestParam(required = false) @Min(0) Integer page,
            @RequestParam(required = false) @Min(1) @Max(100) Integer size,
            @RequestParam(required = false, defaultValue = "false") boolean ascending,
            @RequestParam(required = false, defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false) String offerType, // normal/promotional/both
            @RequestParam(required = false) String location,  // all/region/global
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String program,   // spot_on/milestone
            @RequestParam(required = false) String amountOption,
            @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd") Date endDate,
            @RequestParam(required = false) String search
    ) {
        Pageable pageable = dashboard ? Pageable.unpaged() : PageRequest.of(
                page != null ? page : 0,
                size != null ? size : 10,
                ascending ? Sort.Direction.ASC : Sort.Direction.DESC,
                sortBy
        );

        return ResponseEntity.ok(
                dashboardService.getOffers(id, role, dashboard, pageable, offerType, location, position, program,amountOption, startDate, endDate, search)
        );
    }


    // 🔹 GET : Top 5 Referrals Based on date
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/latest/{referrerId}")
    public ResponseEntity<Page<CandidateDashboardResponse>> getLastFiveCandidates(
            @PathVariable @NotNull @Positive Long referrerId,
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "5") @Min(1) @Max(100) int size,
            @RequestParam(required = false, defaultValue = "false") boolean ascending,
            @RequestParam(required = false, defaultValue = "createdDate") String sortBy) {
        SecurityUtils.assertEmployeeAccess(referrerId);
        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<CandidateDashboardResponse> all = dashboardService.getLastFiveCandidatesByEmployee(referrerId,pageable);
        return ResponseEntity.ok(all);
    }

    // 🔹 GET: Top 5 Recent Referrals
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/recentReferrals")
    public ResponseEntity<List<Map<String, Object>>> getRecentReferrals(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int size) {
        List<Map<String, Object>> recentReferrals = dashboardService.getRecentReferrals(page,size);
        return ResponseEntity.ok(recentReferrals);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/stats/referrals/{employeeId}")
    public ResponseEntity<List<ReferralStatsResponse>> getReferrals(@Valid @PathVariable Long employeeId,
                                                                    @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                                                    @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate){
        SecurityUtils.assertEmployeeAccess(employeeId);
        return ResponseEntity.ok(candidateService.getReferralsByDate(employeeId,startDate,endDate));
   }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/stats/payouts/{employeeId}")
    public ResponseEntity<List<PayoutStatResponse>> getPayouts(@PathVariable Long employeeId,
                                                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate){
        SecurityUtils.assertEmployeeAccess(employeeId);
        return ResponseEntity.ok(candidateService.getPayoutsByDate(employeeId,startDate,endDate));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/stats/payoutSummary")
    public ResponseEntity<List<PayoutSummaryResponse>> getPayoutSummary(@RequestParam(required = false) String reqId, @RequestParam(required = false) String location,
                                                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate){

        return ResponseEntity.ok(candidateService.getPayoutSummaryByDate(location,startDate,reqId,endDate));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/stats/overview")
    public ResponseEntity<List<CandidateApplied>> getCandidates(@RequestParam(required = false) String reqId, @RequestParam(required = false) String location,
                                                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate){
        return ResponseEntity.ok(candidateService.getCandidateStatByDate(reqId,location,startDate,endDate));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/stats/funnel")
    public ResponseEntity<Map<String, Object>> getCandidateFunnel(
            @RequestParam(required = false) String reqId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        return ResponseEntity.ok(candidateService.getCandidateFunnel(reqId, location, startDate, endDate));
    }



}
