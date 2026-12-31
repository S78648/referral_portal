package com.portal.referralportal.service;

import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.enums.OfferSubType;
import com.portal.referralportal.enums.OfferType;
import com.portal.referralportal.dto.response.CandidateDashboardResponse;
import com.portal.referralportal.dto.response.ReferralOfferResponse;
import com.portal.referralportal.model.*;
import com.portal.referralportal.repository.*;
import com.portal.referralportal.repository.helper.specification.OfferSpecification;
import com.portal.referralportal.util.OfferSortUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final CandidateRepository candidateRepository;
    private final ReferralOfferRepository referralOfferRepository;
    private final JobDetailRepository jobDetailRepository;
    private final EmployeeRepository employeeRepository;
    private final RecruiterRepository recruiterRepository;

    @Autowired
    public DashboardService(CandidateRepository candidateRepository,
                            ReferralOfferRepository referralOfferRepository,
                            JobDetailRepository jobDetailRepository,
                            EmployeeRepository employeeRepository, RecruiterRepository recruiterRepository) {
        this.candidateRepository = candidateRepository;
        this.referralOfferRepository = referralOfferRepository;
        this.jobDetailRepository = jobDetailRepository;
        this.employeeRepository = employeeRepository;
        this.recruiterRepository = recruiterRepository;
    }

    public List<Map<String, Object>> getRecentReferrals(int page,int size) {
        // Fetch top 5 candidates who applied
        List<Candidate> candidateList = candidateRepository.findTopByAppliedTrueOrderByDateReferredDesc();

        List<Map<String, Object>> response = new ArrayList<>();

        for (Candidate candidate : candidateList) {
            // Fetch ReferralOffer using reqId
            ReferralOffer referralOffer = referralOfferRepository.findByJobDetail(candidate.getJobDetail());

            // Fetch JobDetail using reqId
            JobDetail jobDetail = jobDetailRepository.findByReqId(candidate.getJobDetail().getReqId());

            // Prepare the map
            Map<String, Object> candidateMap = new HashMap<>();
            candidateMap.put("candidateId", candidate.getId());
            candidateMap.put("candidateName", candidate.getName()); // Adjust getter name as per your entity
            candidateMap.put("referralOffer", referralOffer);
            candidateMap.put("jobDetail", jobDetail);
            candidateMap.put("description", jobDetail != null && jobDetail.getDescription() != null
                    ? jobDetail.getDescription()
                    : "");

            response.add(candidateMap);
        }

        return paginate(response,page,size);
    }

    private static <T> List<T> paginate(List<T> items, int page, int size) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        int fromIndex = Math.min(page * size, items.size());
        int toIndex = Math.min(fromIndex + size, items.size());
        if (fromIndex >= toIndex) {
            return Collections.emptyList();
        }
        return items.subList(fromIndex, toIndex);
    }


    public Page<CandidateDashboardResponse> getLastFiveCandidatesByEmployee(Long referrerId, Pageable pageable) {
        return candidateRepository.findLastFiveCandidatesByEmployee(referrerId, pageable);
    }



    public List<ReferralOfferResponse> mapToDTO(List<ReferralOffer> offers) {
        return offers.stream().map(offer -> {
            JobDetail job = jobDetailRepository.findByReqId(offer.getReqId());
            Long totalReferrals = candidateRepository.countByReqId(offer.getReqId());
            String type = (offer.getOfferType().equalsIgnoreCase(OfferType.NORMAL.name()))?OfferType.NORMAL.name():((OfferSubType.SPOT_ON.name()).equalsIgnoreCase(offer.getType())?"spot_on":"milestone");
            return new ReferralOfferResponse(
                    job.getReqId(),
                    offer.getId(),
                    offer.getOfferType(),
                    type,
                    offer.getCreatedDate(),
                    job.getPosition(),
                    job.getLocation(),
                    job.getCountry(),
                    job.getJobMode(),
                    job.getJobType(),
                    offer.getAmount(),
                    (job.getDescription() != null && !job.getDescription().isBlank())
                            ? job.getDescription()
                            : "Join our team as a " + job.getPosition() +
                              " in " + job.getLocation() +
                              ". You’ll collaborate with talented professionals, work on impactful projects, " +
                              "and contribute to the success of our organization.",
                    totalReferrals,
                    offer.getStartDate(),
                    offer.getEndDate(),
                    job.getJobPositions(),
                    job.getSalaryMin(),
                    job.getSalaryMax()
            );

        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<ReferralOfferResponse> getOffers(
            Long id,
            String role,
            boolean dashboard,
            Pageable pageable,
            String offerType,
            String location,
            String position,
            String program,
            String amountOption,
            Date startDate,
            Date endDate,
            String search
    ) {
        // 1️⃣ Resolve country
        String country = switch (role.toLowerCase()) {
            case "employee" -> Optional.ofNullable(employeeRepository.findCountryById(id))
                    .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + id));
            case "recruiter" -> Optional.ofNullable(recruiterRepository.findCountryById(id))
                    .orElseThrow(() -> new RuntimeException("Recruiter not found with ID: " + id));
            default -> throw new IllegalArgumentException("Invalid role: " + role);
        };

        // 2️⃣ Dashboard mode
        if (dashboard) {
            Page<ReferralOffer> topOffersPage =
                    referralOfferRepository.findTop5ByCountry(country, PageRequest.of(0, 5));
            return new PagedResponse<>(
                    mapToDTO(topOffersPage.getContent()),
                    topOffersPage.getNumber(),
                    topOffersPage.getTotalPages(),
                    topOffersPage.getTotalElements(),"",""
            );
        }

        // 3️⃣ Apply filters via Specification
        Specification<ReferralOffer> spec = OfferSpecification.withFilters(
                offerType, location, position, program, amountOption, startDate, endDate, search
        );

        Pageable sortedPageable = OfferSortUtil.applySorting(pageable, amountOption);
        Page<ReferralOffer> pageResult = referralOfferRepository.findAll(spec, sortedPageable);

        return new PagedResponse<>(
                mapToDTO(pageResult.getContent()),
                pageResult.getNumber(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements(),"",""
        );
    }





}
