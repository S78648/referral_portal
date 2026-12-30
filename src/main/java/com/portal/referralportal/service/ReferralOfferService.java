package com.portal.referralportal.service;

import com.portal.referralportal.audit.Auditable;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.enums.OfferSubType;
import com.portal.referralportal.enums.OfferType;
import com.portal.referralportal.exception.EntityNotFoundException;
import com.portal.referralportal.exception.ResourceNotFoundException;
import com.portal.referralportal.dto.request.Milestones;
import com.portal.referralportal.model.*;
import com.portal.referralportal.dto.request.ReferralOfferRequest;
import com.portal.referralportal.dto.response.ReferralOfferResponse;
import com.portal.referralportal.repository.*;
import com.portal.referralportal.util.DefaultValues;
import com.portal.referralportal.util.MessageConstants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.portal.referralportal.util.DefaultValues.STATUS_ACTIVE;

@Service
public class ReferralOfferService {

    private final ReferralOfferRepository referralOfferRepository;
    private final JobDetailRepository jobDetailRepository;
    private final MilestoneRepository milestoneRepository;
    private final CandidateRepository candidateRepository;
    private final MerchandiseRepository merchandiseRepository;
    private final JobDetailService jobDetailService;
    private final RecruiterRepository recruiterRepository;

    public ReferralOfferService(ReferralOfferRepository referralOfferRepository,
                                JobDetailRepository jobDetailRepository,
                                MilestoneRepository milestoneRepository, CandidateRepository candidateRepository, MerchandiseRepository merchandiseRepository, JobDetailService jobDetailService,
                                RecruiterRepository recruiterRepository) {
        this.referralOfferRepository = referralOfferRepository;
        this.jobDetailRepository = jobDetailRepository;
        this.milestoneRepository = milestoneRepository;
        this.candidateRepository = candidateRepository;
        this.merchandiseRepository = merchandiseRepository;
        this.jobDetailService = jobDetailService;
        this.recruiterRepository = recruiterRepository;
    }

    @Transactional
    public Merchandise addMerchandise(String name) {
        Merchandise merchandise = Merchandise.builder()
                .name(name)
                .build();
        return merchandiseRepository.save(merchandise);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllMerchandise() {
        return merchandiseRepository.findAll()
                .stream()
                .map(m -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", m.getId());
                    data.put("name", m.getName());
                    return data;
                })
                .collect(Collectors.toList());
    }





    @Auditable(action = "UPDATE_REFERRAL_OFFER", entity = "ReferralOffer", idParam = "id")
    public Map<String, Object> updateOfferEndDate(Long offerId, Date endDate) {
        // Step 1: Fetch existing offer
        ReferralOffer offer = referralOfferRepository.findById(offerId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(MessageConstants.REFERRAL_OFFER_NOT_FOUND,offerId)));

        // Step 2: Update end date
        offer.setEndDate(endDate);

        // Step 3: Save updated offer
        referralOfferRepository.save(offer);

        // Step 4: Build response
        Map<String, Object> response = new HashMap<>();
        response.put("message",MessageConstants.REFERRALOFFER_UPDATED_SUCCESS );
        response.put("offerId", offerId);
        response.put("updatedEndDate", endDate);

        return response;
    }


    public Map<String, Object> getReferralOfferDetails(Long offerId) {
        ReferralOffer offer = referralOfferRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("ReferralOffer"));

        JobDetail job = jobDetailRepository.findByReqId(offer.getReqId());

        List<Milestone> milestones = Collections.emptyList();
        if (OfferType.PROMOTIONAL.name().equalsIgnoreCase(offer.getOfferType()) &&
                OfferSubType.MILESTONE.name().equalsIgnoreCase(offer.getType())) {
            milestones = milestoneRepository.findByReferralOffer_IdOrderByStageOrderAsc(offerId);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("offerDetails", offer);
        response.put("jobDetails", job);
        response.put("milestones", milestones);
        response.put("jobDescription", jobDetailService.generateDummyDescription(job));

        return response;
    }

    public PagedResponse<ReferralOfferResponse> getReferralOfferCardDetails(Long offerId) {
        ReferralOffer offer = referralOfferRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("ReferralOffer"));

        ReferralOfferResponse response = getReferralOffer(offer);

        return new PagedResponse<>(
                List.of(response),   // Single item list
                0,                   // currentPage
                1,                   // totalPages
                1,                   // totalElements
                null,                // sortBy (if any)
                null                 // sortDirection
        );
    }



    @Auditable(action = "CREATE_REFERRAL_OFFER", entity = "ReferralOffer", captureBefore = false)
    @Transactional
    public ReferralOffer createNormalReferralOffer(ReferralOfferRequest request) {
        // Validate uniqueness
        JobDetail jobDetail = jobDetailRepository.findByReqId(request.reqId());
        validateJobAndOfferUniqueness(jobDetail);

        // Build base offer with enum
        ReferralOffer offer = buildBaseOffer(request, request.offerType());

        // Set defaults for normal offer
        offer.setType(OfferSubType.NONE.name()); // using enum
        offer.setAmount(0.0);

        offer.setAmount(request.amount());
        offer.setTimePeriod(request.timePeriod());

        return referralOfferRepository.save(offer);
    }

    @Auditable(action = "CREATE_REFERRAL_OFFER", entity = "ReferralOffer", captureBefore = false)
    @Transactional
    public ReferralOffer createPromotionalReferralOffer(ReferralOfferRequest request) {
        JobDetail jobDetail = jobDetailRepository.findByReqId(request.reqId());
        validateJobAndOfferUniqueness(jobDetail);
        ReferralOffer offer = buildBaseOffer(request, request.offerType());
        Merchandise merchandise = null;
        if(request.incentiveType().equalsIgnoreCase("merchandise")){
            Optional<Merchandise> merchandiseOpt = merchandiseRepository.findById(request.merchandiseId());
            if(merchandiseOpt.isPresent()){
                merchandise = merchandiseOpt.get();
            }
        }

        switch (request.type()) {
            case SPOT_ON:
                if (request.amount() == null || request.amount() < 0) {
                    throw new RuntimeException("Amount is required for spot_on offer");
                }
                offer.setAmount(request.amount());
                offer.setProgramName(request.programName());
                offer.setMerchandise(merchandise);
                offer.setTimePeriod(request.timePeriod());
                offer.setIncentiveType(request.incentiveType());
                offer.setType(OfferSubType.SPOT_ON.name());
                return referralOfferRepository.save(offer);
            case MILESTONE:
                offer.setType(OfferSubType.MILESTONE.name());

                double totalAmount = request.milestones().stream()
                        .mapToDouble(Milestones::amount)
                        .sum();
                offer.setAmount(totalAmount);
                offer.setProgramName(request.programName());
                offer.setMerchandise(merchandise);
                offer.setTimePeriod(request.timePeriod());
                offer.setIncentiveType(request.incentiveType());
                ReferralOffer savedOffer = referralOfferRepository.save(offer);

                for (Milestones m : request.milestones()) {
                    Milestone milestone = getMilestone(m, savedOffer);
                    milestoneRepository.save(milestone);
                }

                return savedOffer;

            default:
                throw new RuntimeException("Unsupported promotional offerType: " + request.type());
        }
    }

    private static Milestone getMilestone(Milestones m, ReferralOffer savedOffer) {
        Milestone milestone = new Milestone();
        milestone.setReferralOffer(savedOffer);
        milestone.setStageName(m.stageName());
        milestone.setStageOrder(m.stageOrder());
        milestone.setStageAmount(m.amount());
        milestone.setCreatedDate(new Date());
        milestone.setUpdatedDate(new Date());
        milestone.setMerchandiseId(m.merchandiseId());
        milestone.setIncentiveType(m.incentiveTpe());
        milestone.setMerchandiseEligibilityPeriod(m.merchandiseEligibilityPeriod());
        return milestone;
    }


    private void validateJobAndOfferUniqueness(JobDetail jobDetail) {
        if (jobDetail == null) {
            throw new RuntimeException("Job with reqId " + jobDetail.getReqId() + " not found");
        }
        if (referralOfferRepository.existsByJobDetail(jobDetail)) {
            throw new RuntimeException("Referral offer already exists for job with reqId " + jobDetail.getReqId());
        }
    }

    private ReferralOffer buildBaseOffer(ReferralOfferRequest request, OfferType offerType) {
        ReferralOffer offer = new ReferralOffer();
        Optional<Recruiter> recruiterOpt = recruiterRepository.findById(request.recruiterId());
        Recruiter recruiter = null;
        if(recruiterOpt.isPresent()){
            recruiter = recruiterOpt.get();
        }

        offer.setReqId(request.reqId());
        offer.setOfferType(offerType.name());
        offer.setRecruiter(recruiter);
        offer.setStatus(STATUS_ACTIVE);
        offer.setCreatedDate(new Date());
        offer.setUpdatedDate(new Date());
        offer.setMerchandiseEligibilityPeriod(request.merchandiseEligibilityPeriod());
        setOfferDates(offer, request.startDate(), request.endDate());
        return offer;
    }

    private void setOfferDates(ReferralOffer offer, String startDate, String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DefaultValues.DATE_FORMAT_YYYY_MM_DD);

            if (startDate != null && !startDate.isEmpty()) {
                Date parsedStart = sdf.parse(startDate);
                offer.setStartDate(parsedStart);
            }

            if (endDate != null && !endDate.isEmpty()) {
                Date parsedEnd = sdf.parse(endDate);
                offer.setEndDate(parsedEnd);
            }

            if (offer.getStartDate() != null && offer.getEndDate() != null &&
                    offer.getStartDate().after(offer.getEndDate())) {
                throw new RuntimeException("Start date cannot be after end date.");
            }

        } catch (Exception e) { // remove generic exceptions
            throw new RuntimeException("Invalid date format. Use yyyy-MM-dd", e);
        }
    }


    public List<ReferralOfferResponse> getAllReferralOffers() {
        return referralOfferRepository.findAllReferralOffersWithJob();
    }

    public ReferralOfferResponse getReferralOffer(ReferralOffer offer) {
        JobDetail job = jobDetailRepository.findByReqId(offer.getReqId());
        Long totalReferrals = candidateRepository.countByReqId(offer.getReqId());

        // Determine type (NORMAL, SPOT_ON, or MILESTONE)
        String type;
        if (OfferType.NORMAL.name().equalsIgnoreCase(offer.getOfferType())) {
            type = OfferType.NORMAL.name();
        } else if (OfferSubType.SPOT_ON.name().equalsIgnoreCase(offer.getType())) {
            type = "SPOT_ON";
        } else {
            type = "MILESTONE";
        }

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
                "Join our dynamic team as a " + job.getPosition() +
                        " located in " + job.getLocation() +
                        ". You will work on exciting projects, collaborate with talented peers, " +
                        "and help drive innovation in our organization.",
                totalReferrals,
                offer.getStartDate(),
                offer.getEndDate(),
                job.getJobPositions(),
                job.getSalaryMin(),
                job.getSalaryMax()
        );
    }



    public Map<String, Object> getOffersByRecruiter(Long recruiterId, String offerType, String type, String incentiveType) {
        Map<String, Object> responseMap = new LinkedHashMap<>();

        Recruiter recruiter = recruiterRepository.findById(recruiterId).orElseThrow();

        List<ReferralOffer> offers = referralOfferRepository
                .findByRecruiterAndOfferTypeAndTypeAndIncentiveType(
                        recruiter, offerType, type, incentiveType
                );

        if (offers.isEmpty()) {
            responseMap.put("message", "No referral offers found for given filters.");
            return responseMap;
        }

        for (ReferralOffer offer : offers) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("programId", offer.getId());
            details.put("reqId", offer.getReqId());
            details.put("offerType", offer.getOfferType());
            details.put("type", offer.getType());
            details.put("startDate", offer.getStartDate());
            details.put("endDate", offer.getEndDate());
            details.put("amount", offer.getAmount());
            details.put("incentiveType", offer.getIncentiveType());
            details.put("merchandiseId", offer.getMerchandise().getId());
            details.put("timePeriod", offer.getTimePeriod());
            details.put("status", offer.getStatus());
            details.put("createdDate", offer.getCreatedDate());
            details.put("updatedDate", offer.getUpdatedDate());

            // handle milestone case
            if ("PROMOTIONAL".equalsIgnoreCase(offer.getOfferType()) &&
                    "MILESTONE".equalsIgnoreCase(offer.getType())) {

                List<Milestone> milestones = milestoneRepository
                        .findByReferralOffer_IdOrderByStageOrderAsc(offer.getId());

                List<Map<String, Object>> milestoneList = new ArrayList<>();
                for (Milestone m : milestones) {
                    Map<String, Object> stage = new LinkedHashMap<>();
                    stage.put("id", m.getId());
                    stage.put("stageOrder", m.getStageOrder());
                    stage.put("stageName", m.getStageName());
                    stage.put("stageAmount", m.getStageAmount());
                    stage.put("incentiveType", m.getIncentiveType());
                    stage.put("merchandiseId", m.getMerchandiseId());
                    stage.put("merchandiseEligibilityPeriod", m.getMerchandiseEligibilityPeriod());
                    stage.put("createdDate", m.getCreatedDate());
                    stage.put("updatedDate", m.getUpdatedDate());
                    milestoneList.add(stage);
                }

                details.put("milestones", milestoneList);
            }

            responseMap.put(offer.getProgramName(), details);
        }

        return responseMap;
    }



}

