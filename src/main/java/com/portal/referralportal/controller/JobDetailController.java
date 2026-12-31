package com.portal.referralportal.controller;

import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.custom.Requisition;
import com.portal.referralportal.dto.request.JobDetailRequest;
import com.portal.referralportal.dto.response.JobDetailResponse;
import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.repository.CandidateRepository;
import com.portal.referralportal.service.JobDetailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@Validated
public class JobDetailController {

    private final JobDetailService jobDetailService;
    private final CandidateRepository candidateRepository;

    public JobDetailController(JobDetailService jobDetailService, CandidateRepository candidateRepository) {
        this.jobDetailService = jobDetailService;
        this.candidateRepository = candidateRepository;
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @PostMapping()
    public ResponseEntity<JobDetail> createJobOffer(@Valid @RequestBody JobDetailRequest request) {
        JobDetail response = jobDetailService.createJobOffer(request);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping
    public ResponseEntity<PagedResponse<JobDetailResponse>> getAllJobOffers(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "5") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String reqId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String location) {

        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<JobDetailResponse> response = jobDetailService.getAllJobOffers(reqId, location, search,pageable);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/description/{reqId}")
    public ResponseEntity<String> getDescriptionData(@PathVariable String reqId){
        return ResponseEntity.ok(jobDetailService.getDescription(reqId));
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/filter/requisition")
    public ResponseEntity<List<Requisition>> getRequisitionFilter() {
        List<Requisition> reqList = jobDetailService.getReqIds();
        return ResponseEntity.ok(reqList);
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/filter/positions")
    public ResponseEntity<List<String>> getPositionFilter(){
        List<String> jobNames = jobDetailService.getJobNames();
        return ResponseEntity.ok(jobNames);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/filter/stages")
    public ResponseEntity<List<String>> getStagesFilter() {
        // 🔹 Dummy interview stages
        List<String> stages =jobDetailService.getStageName();
        return ResponseEntity.ok(stages);
    }



    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping("/filter/locations")
    public ResponseEntity<List<String>> getLocations() {
        return ResponseEntity.ok(jobDetailService.getLocations());
    }

}
