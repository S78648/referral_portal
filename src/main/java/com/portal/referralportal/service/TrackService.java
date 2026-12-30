package com.portal.referralportal.service;

import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.response.CandidateTrackResponse;
import com.portal.referralportal.enums.CandidateStatus;
import com.portal.referralportal.exception.ResourceNotFoundException;
import com.portal.referralportal.model.Candidate;
import com.portal.referralportal.model.Employee;
import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.model.ReferralOffer;
import com.portal.referralportal.repository.*;
import com.portal.referralportal.repository.helper.impl.CandidateSortHelper;
import com.portal.referralportal.util.DynamicSortUtil;
import com.portal.referralportal.repository.helper.specification.CandidateSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TrackService {

    private final CandidateService candidateService;
    private final ReferralOfferRepository referralOfferRepository;
    private final JobDetailRepository jobDetailRepository;
    private final CandidateRepository candidateRepository;
    private final PayoutService payoutService;
    private final EmployeeRepository employeeRepository;
    private final DynamicSortUtil dynamicSortUtil;
    private final CandidateSortHelper candidateSortHelper;

    public TrackService(CandidateService candidateService, ReferralOfferRepository referralOfferRepository, JobDetailRepository jobDetailRepository, CandidateRepository candidateRepository, PayoutService payoutService, EmployeeRepository employeeRepository, DynamicSortUtil dynamicSortUtil, CandidateSortHelper candidateSortHelper) {
        this.candidateService = candidateService;
        this.referralOfferRepository = referralOfferRepository;
        this.jobDetailRepository = jobDetailRepository;
        this.candidateRepository = candidateRepository;
        this.payoutService = payoutService;
        this.employeeRepository = employeeRepository;
        this.dynamicSortUtil = dynamicSortUtil;
        this.candidateSortHelper = candidateSortHelper;
    }

    public ResponseEntity<Map<String, Integer>> getCandidateCount(Long employeeId) {
        List<Candidate> candidates = candidateRepository.findByReferrerIdAndAppliedTrue(employeeId);

        int hired = 0, onProcess = 0, rejected = 0;

        for (Candidate candidate : candidates) {
            String status = candidate.getStage();
            if ("Completed".equalsIgnoreCase(status)) {
                hired++;
            } else if ("Rejected".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
                rejected++;
            } else {
                onProcess++;
            }
        }
        Map<String, Integer> countMap = new HashMap<>();
        countMap.put("Total Candidate Hired", hired);
        countMap.put("Total Candidate On Process", onProcess);
        countMap.put("Total Candidate Rejected", rejected);

        return ResponseEntity.ok(countMap);
    }


    public ResponseEntity<List<Map<String, Object>>> getEmployeeList(String name, String email) {
        List<Employee> employees = employeeRepository.findAll();

        // Apply filtering
        if (name != null && !name.trim().isEmpty()) {
            String nameLower = name.toLowerCase();
            employees = employees.stream()
                    .filter(emp -> emp.getName() != null && emp.getName().toLowerCase().contains(nameLower))
                    .collect(Collectors.toList());
        }
        if (email != null && !email.trim().isEmpty()) {
            String emailLower = email.toLowerCase();
            employees = employees.stream()
                    .filter(emp -> emp.getEmail() != null && emp.getEmail().toLowerCase().contains(emailLower))
                    .collect(Collectors.toList());
        }

        // Map employee data + referral counts
        List<Map<String, Object>> response = employees.stream().map(emp -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Id", emp.getId());
            map.put("Agents", emp.getName());
            map.put("Position", emp.getPosition());
            map.put("IDNumber", "ID #" + String.format("%08d", emp.getId()));
            map.put("ContactNumber", emp.getMobileNumber());
            map.put("EmailAddress", emp.getEmail());

            List<Candidate> candidates = candidateRepository.findByReferrerIdAndAppliedTrue(emp.getId());
            long totalReferrals = candidates.size();
            long pendingReferrals = candidates.stream()
                    .filter(c -> "Pending".equalsIgnoreCase(c.getStage()))
                    .count();
            long completedReferrals = candidates.stream()
                    .filter(c -> "Completed".equalsIgnoreCase(c.getStage()))
                    .count();

            map.put("TotalReferrals", totalReferrals);
            map.put("PendingReferrals", pendingReferrals);
            map.put("CompletedReferrals", completedReferrals);

            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    public Map<String, Object> getEmployeeDetails(Long employeeId) {
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeId));


        // Fetch candidates referred by this employee
        List<Candidate> candidates = candidateRepository.findByReferrerIdAndAppliedTrue(employeeId);

        // Counts
        long totalReferred = candidates.size();
        long hiredCount = candidates.stream().filter(c -> "Completed".equalsIgnoreCase(c.getStage())).count();
        long onProcessCount = candidates.stream().filter(c -> !"Completed".equalsIgnoreCase(c.getStage())
                && !"Rejected".equalsIgnoreCase(c.getStage())).count();
        long rejectedCount = candidates.stream().filter(c -> "Rejected".equalsIgnoreCase(c.getStage())).count();

        // Candidate list
        List<Map<String, Object>> candidateList = candidates.stream().map(c -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("candidateName", c.getName());
            JobDetail jobDetail = jobDetailRepository.findByReqId(c.getJobDetail().getReqId());
            map.put("positionApplied", jobDetail != null ? jobDetail.getPosition() : "N/A");
            map.put("emailAddress", c.getEmail());
            map.put("referredDate", c.getCreatedDate());
            map.put("status", getStatusFromStage(c.getStage())); // Helper method for mapping
            return map;
        }).collect(Collectors.toList());

        // Final Response
        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> employeeDetails = new LinkedHashMap<>();
        employeeDetails.put("agentName", emp.getName());
        employeeDetails.put("employeeNumber", "ID #" + String.format("%08d", emp.getId()));
        employeeDetails.put("emailAddress", emp.getEmail());
        employeeDetails.put("totalCandidateReferred", totalReferred);
        employeeDetails.put("totalCandidateHired", hiredCount);
        employeeDetails.put("totalCandidateOnProcess", onProcessCount);
        employeeDetails.put("totalCandidateRejected", rejectedCount);

        response.put("employeeDetails", employeeDetails);
        response.put("referralDetails", candidateList);

        return response;
    }

    private String getStatusFromStage(String stage) {
        return switch (stage.toLowerCase()) {
            case "completed" -> "Hired";
            case "rejected" -> "Rejected";
            case "pending" -> "Pending Review";
            default -> stage;
        };
    }




    //EMPLOYEE

    @Transactional(readOnly = true)
    public PagedResponse<CandidateTrackResponse> getCandidateTracks(
            Long employeeId,
            String status,
            String country,
            String position,
            String searchValue,
            String program,
            int page,
            int size,
            String sortBy,
            boolean ascending,
            String stage
    ) {
        // ✅ Define pageable
        Pageable pageable = PageRequest.of(
                page, size,
                ascending ? Sort.Direction.ASC : Sort.Direction.DESC,
                sortBy
        );

        // ✅ Fetch candidates with filters
        Specification<Candidate> candidatePage = CandidateSpecification.withFilters(status, country, position, searchValue, null, null, employeeId, program,stage,null,null,null,null,"PROMOTIONAL");

        // 🧠 Define DTO → field extractors for in-memory sorting
        Map<String, Function<CandidateTrackResponse, Comparable>> fieldExtractors = Map.of(
                "position", CandidateTrackResponse::position,
                "candidateName", CandidateTrackResponse::candidateName,
                "email", CandidateTrackResponse::email,
                "employmentStatus", CandidateTrackResponse::employmentStatus,
                "type", CandidateTrackResponse::type,
                "currentStage", CandidateTrackResponse::currentStage,
                "referredDate", CandidateTrackResponse::referredDate
        );


        // ✅ Use the generic dynamic sorting utility
        Page<CandidateTrackResponse> resultPage = dynamicSortUtil.fetchWithConditionalSorting(
                candidateRepository,
                candidatePage,
                pageable,
                Candidate.class,
                c -> mapCandidateToTrackResponse(
                        c,
                        jobDetailRepository.findByReqId(c.getJobDetail().getReqId()),
                        referralOfferRepository.findByJobDetail(c.getJobDetail())
                ),
                fieldExtractors,
                candidateSortHelper
        );

        String effectiveSortBy = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getProperty()
                : "createdDate";

        String sortDirection = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getDirection().name()
                : "DESC";

        // ✅ Return paginated response
        return new PagedResponse<>(
                resultPage.getContent(),
                resultPage.getNumber() + 1,
                resultPage.getTotalPages(),
                resultPage.getTotalElements(),
                effectiveSortBy,
                sortDirection
        );
    }

    private CandidateTrackResponse mapCandidateToTrackResponse(Candidate candidate, JobDetail job,ReferralOffer offer) {
        // Determine employmentStatus
        String status = candidate.getStatus();
        String employmentStatus;
        if (CandidateStatus.COMPLETED.name().equalsIgnoreCase(status)) {
            employmentStatus = "Hired";
        } else if (CandidateStatus.REJECTED.name().equalsIgnoreCase(status) || CandidateStatus.CANCELLED.name().equalsIgnoreCase(status)) {
            employmentStatus = "Rejected";
        } else {
            employmentStatus = "On Process";
        }

        return new CandidateTrackResponse(
                candidate.getId(),
                candidate.getName(),
                candidate.getEmail(),
                candidate.getLocation(),       // country
                job != null ? job.getPosition() : null, // position
                employmentStatus,
                candidate.getStage(), // currentStage
                offer.getType(),
                candidate.getCreatedDate()      // referredDate
        );
    }




}
