package com.portal.referralportal.controller;

import com.portal.referralportal.configuration.SecurityUtils;
import com.portal.referralportal.dto.custom.JourneyActivity;
import com.portal.referralportal.dto.custom.JourneyStage;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.response.CandidateDashboardResponse;
import com.portal.referralportal.dto.response.CandidateDetailResponse;
import com.portal.referralportal.dto.response.CandidateJourneyResponse;
import com.portal.referralportal.dto.response.CandidateUnifiedResponse;
import com.portal.referralportal.model.*;
import com.portal.referralportal.dto.request.ReferCandidateRequest;
import com.portal.referralportal.service.CandidateService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/candidates")
@Validated
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        return ResponseEntity.ok(candidateService.getAllCandidates());
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/list/{offerId}")
    public ResponseEntity<Page<CandidateDashboardResponse>> getCandidateListByOffers(@PathVariable @NotNull @Positive Long offerId,
                                                                                     @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
                                                                                     @RequestParam(required = false, defaultValue = "5") @Min(1) @Max(100) int size,
                                                                                     @RequestParam(required = false, defaultValue = "false") boolean ascending,
                                                                                     @RequestParam(required = false, defaultValue = "createdDate") String sortBy,
                                                                                     @RequestParam(required = false) String reqId,
                                                                                     @RequestParam(required = false) String location,
                                                                                     @RequestParam(required = false) String search){

        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<CandidateDashboardResponse> response = candidateService.getCandidateByReferralOffer(offerId,pageable,reqId,location,search);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/referral-list/{employeeId}")
    public ResponseEntity<PagedResponse<CandidateUnifiedResponse>> getReferralList(
            @PathVariable @NotNull @Positive Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false,defaultValue = "10") int size,
            @RequestParam(required = false,defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false,defaultValue = "true") boolean ascending,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd") Date referredDate
    ) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        return ResponseEntity.ok(candidateService.getCandidates(employeeId, "referral", page, size, sortBy, ascending,null,referredDate,location,null,null,null,null,search,status));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/tracker")
    public ResponseEntity<PagedResponse<CandidateUnifiedResponse>> getCandidateTracker(
            @RequestParam(required = false,defaultValue = "0") int page,
            @RequestParam(required = false,defaultValue = "10") int size,
            @RequestParam(required = false,defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false,defaultValue = "true") boolean ascending,
            @RequestParam(required = false) String stage,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(candidateService.getCandidates(null, "tracker", page, size, sortBy, ascending,stage,null,null,null,null,null,null,search,null));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/credit-history/{employeeId}")
    public ResponseEntity<PagedResponse<CandidateUnifiedResponse>> getCreditHistory(
            @PathVariable @NotNull @Positive Long employeeId,
            @RequestParam(required = false,defaultValue = "0") int page,
            @RequestParam(required = false,defaultValue = "10") int size,
            @RequestParam(required = false,defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false,defaultValue = "true") boolean ascending,
            @RequestParam(required = false) String stage,
            @RequestParam(required = false) String program,
            @RequestParam(required = false) String creditStatus,
            @RequestParam(required = false) String amount,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd") Date creditDate
    ) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        return ResponseEntity.ok(candidateService.getCandidates(employeeId, "credit", page, size, sortBy, ascending,stage,null,null,program,amount,creditDate,creditStatus,search,null));
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/detail/{candidateId}")
    public ResponseEntity<CandidateDetailResponse> getCandidateDetailsApi(@PathVariable @NotNull @Positive Long candidateId){
        return ResponseEntity.ok(candidateService.getCandidateDetails(candidateId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/journey/{candidateId}")
    public ResponseEntity<CandidateJourneyResponse> getCandidateJourney(
            @PathVariable @NotNull @Positive Long candidateId) {

        // 🔹 Dummy static data for now (to be replaced by service later)
        List<JourneyStage> overview = List.of(
                new JourneyStage("Referral Submission", new Date(125, 6, 1), "Completed"),
                new JourneyStage("Application", new Date(125, 6, 3), "Completed"),
                new JourneyStage("Pre-screening", new Date(125, 6, 7), "Completed"),
                new JourneyStage("Assessment", new Date(125, 6, 14), "Completed"),
                new JourneyStage("Maya Interview", new Date(125, 6, 16), "Completed"),
                new JourneyStage("Recruiter Interview", new Date(125, 6, 19), "Completed"),
                new JourneyStage("Manager Interview", new Date(125, 6, 25), "Completed"),
                new JourneyStage("Offer Letter", null, "On Process"),
                new JourneyStage("Background Check", null, "Pending"),
                new JourneyStage("Pre-boarding", null, "Pending")
        );

        List<JourneyActivity> activities = List.of(
                new JourneyActivity("Identity Verification", new Date(125, 10, 11, 20, 0), "Scheduled"),
                new JourneyActivity("Manuel Toleza received her assessment", new Date(125, 10, 11, 20, 0), "Completed"),
                new JourneyActivity("Manuel Toleza completed her assessment", new Date(125, 10, 11, 20, 0), "Completed"),
                new JourneyActivity("Application was received for pre-screening", new Date(125, 10, 11, 20, 0), "Completed"),
                new JourneyActivity("Manuel Toleza completed her assessment", new Date(125, 10, 11, 20, 0), "Completed")
        );

        CandidateJourneyResponse response = new CandidateJourneyResponse(overview, activities);

        return ResponseEntity.ok(response);
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @PostMapping("/refer")
    public ResponseEntity<?> referCandidate(@RequestBody ReferCandidateRequest request) {
        candidateService.upsertCandidate(request);
        return ResponseEntity.ok("Maya Bot Link generated successfully");
    }


    //-------------------------------CANDIDATE REGISTER & UPDATE---------------------------------

    // 🔹 POST: Register via MayaBot Link
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @PostMapping("/register")
    public ResponseEntity<String> registerCandidateFromMayaBot(
       @RequestBody ReferCandidateRequest request
       ) {
        String response = candidateService.registerCandidateFromMayaBot(request);
        return ResponseEntity.ok(response);
    }

    // 🔹 POST: Payout Update status and stages of candidate journey and payment
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @PostMapping("/update/status")
    public ResponseEntity<String> updateCandidateStatus(
            @RequestParam String reqId,
            @RequestParam Long candidateId,
            @RequestParam(required = false) String currentMilestoneStage,
            @RequestParam String candidateStatus,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
            @RequestParam(required = false) Date creditDate
    ) {
        candidateService.updateStatus(
                reqId, candidateId, currentMilestoneStage, candidateStatus, creditDate
        );
        return ResponseEntity.ok("Candidate updated successfully");
    }


    //-------------------------------CANDIDATE REGISTER & UPDATE---------------------------------


}
