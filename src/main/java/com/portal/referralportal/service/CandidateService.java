package com.portal.referralportal.service;

import com.portal.referralportal.dto.custom.CandidateApplied;
import com.portal.referralportal.dto.custom.JourneyActivity;
import com.portal.referralportal.dto.custom.JourneyStage;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.response.*;
import com.portal.referralportal.enums.CandidateStatus;
import com.portal.referralportal.enums.MilestoneStatus;
import com.portal.referralportal.enums.OfferSubType;
import com.portal.referralportal.exception.EntityNotFoundException;
import com.portal.referralportal.exception.ResourceNotFoundException;
import com.portal.referralportal.model.*;
import com.portal.referralportal.dto.request.ReferCandidateRequest;
import com.portal.referralportal.repository.*;
import com.portal.referralportal.repository.helper.impl.CandidateSortHelper;
import com.portal.referralportal.util.DynamicSortUtil;
import com.portal.referralportal.repository.helper.specification.CandidateSpecification;
import com.portal.referralportal.util.DefaultValues;
import com.portal.referralportal.util.MessageConstants;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;

@Service
public class CandidateService {

    private static final List<String> DEFAULT_JOURNEY_STAGES = List.of(
            "Referral Submission",
            "Application",
            "Pre-screening",
            "Assessment",
            "Maya Interview",
            "Recruiter Interview",
            "Manager Interview",
            "Offer Letter",
            "Background Check",
            "Pre-boarding"
    );

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private CandidateJourneyStageRepository journeyStageRepository;

    @Autowired
    private CandidateActivityRepository candidateActivityRepository;

    @Autowired
    private TransactionHistoryRepository transactionHistoryRepository;

    @Value("${app.maya.base-url:https://maya.referralportal.local/apply}")
    private String mayaBaseUrl;

    private final ReferralOfferRepository referralOfferRepository;
    private final TransactionsRepository transactionsRepository;
    private final CandidateRepository candidateRepository;
    private final MilestoneRepository milestoneRepository;
    private final CandidateMilestoneRepository candidateMilestoneRepository;
    private final DailyPayoutAuditRepository dailyPayoutAuditRepository;
    private final PayoutService payoutService;
    private final JobDetailRepository jobDetailRepository;
    private final EmployeeRepository employeeRepository;
    private final CandidateSortHelper candidateSortHelper;
    private final DynamicSortUtil dynamicSortUtil;
    private final ProfileService profileService;

    public CandidateService(
            ReferralOfferRepository referralOfferRepository,
            CandidateRepository candidateRepository,
            MilestoneRepository milestoneRepository,
            CandidateMilestoneRepository candidateMilestoneRepository,
            TransactionsRepository transactionsRepository,
            DailyPayoutAuditRepository dailyPayoutAuditRepository,
            PayoutService payoutService,
            JobDetailRepository jobDetailRepository, EmployeeRepository employeeRepository, CandidateSortHelper candidateSortHelper, DynamicSortUtil dynamicSortUtil, ProfileService profileService
    ) {
        this.referralOfferRepository = referralOfferRepository;
        this.candidateRepository = candidateRepository;
        this.milestoneRepository = milestoneRepository;
        this.candidateMilestoneRepository = candidateMilestoneRepository;
        this.transactionsRepository = transactionsRepository;
        this.dailyPayoutAuditRepository = dailyPayoutAuditRepository;
        this.payoutService = payoutService;
        this.jobDetailRepository = jobDetailRepository;
        this.employeeRepository = employeeRepository;
        this.candidateSortHelper = candidateSortHelper;
        this.dynamicSortUtil = dynamicSortUtil;
        this.profileService = profileService;
    }

    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }


    public Page<CandidateDashboardResponse> getCandidateByReferralOffer(
            Long offerId, Pageable pageable, String reqId, String location, String search) {

        // Get requested sort field (default to some DB field if null)
        String sortField = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getProperty()
                : "createdDate";

        boolean sortInDb = isEntityField(Candidate.class, sortField);

        Pageable dbPageable = sortInDb
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted());

        // Step 1: Fetch the data from DB (with or without DB sorting)
        Page<CandidateDashboardResponse> page =
                candidateRepository.getCandidatesByOffer(offerId, reqId, location, search, dbPageable);

        // Step 2: If field is not in DB, apply in-memory sort
        if (!sortInDb) {
            Map<String, Function<CandidateDashboardResponse, Comparable>> fieldExtractors = Map.of(
                    "referrerName", CandidateDashboardResponse::referrerName
            );

            page = candidateSortHelper.applyInMemorySort(page, pageable, Candidate.class, fieldExtractors);
        }

        return page;
    }


    private boolean isEntityField(Class<?> entityClass, String fieldName) {
        try {
            entityClass.getDeclaredField(fieldName);
            return true; // Field exists in entity
        } catch (NoSuchFieldException e) {
            return false; // Field does NOT exist in entity
        }
    }


    public CandidateDetailResponse getCandidateDetails(Long candidateId){
        return candidateRepository.getCandidateDetails(candidateId);
    }

    @Transactional
    public String registerCandidateFromMayaBot(
            ReferCandidateRequest request
    ) {
        ReferralOffer offer = referralOfferRepository.findById(request.referralOfferId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(MessageConstants.REFERRAL_OFFER_NOT_FOUND, request.referralOfferId())));

        Candidate candidate = upsertCandidate(request);
        Transactions transactions = transactionsRepository.findByCandidateIdAndReqId(candidate.getId(), candidate.getJobDetail().getReqId());

        if (transactions == null) {
            transactions = new Transactions();
            transactions.setCandidate(candidate);
            transactions.setReqId(candidate.getJobDetail().getReqId());
            transactions.setCandidateStage(CandidateStatus.ON_PROCESS.name());
            transactions.setCurrentMilestone(candidate.getStage());
            transactions.setTotalAmount(String.valueOf(offer.getAmount()));
            transactions.setDueAmount(String.valueOf(offer.getAmount()));
            transactions.setPaidAmount(DefaultValues.ZERO_AMOUNT);
            transactions.setCreatedDate(new Date());
            transactions.setUpdatedDate(new Date());
            transactions = transactionsRepository.save(transactions);
            recordTransactionHistory(transactions);
        }

        if (OfferSubType.MILESTONE.name().equalsIgnoreCase(offer.getType())) {
            trackMilestonesForCandidate(candidate, offer);
        }

        return MessageConstants.CANDIDATE_REGISTERED_SUCCESSFULLY;
    }

    @Transactional
    public Map<String, Object> referCandidate(ReferCandidateRequest request) {
        Candidate saved = upsertCandidate(request);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("candidateId", saved.getId());
        response.put("reqId", saved.getJobDetail().getReqId());
        response.put("trackingCode", saved.getTrackingCode());
        response.put("referralLink", saved.getReferralLink());
        response.put("message", "Maya Bot Link generated successfully");
        return response;
    }

    // 🔸 Method: Find or Create Candidate
    public Candidate upsertCandidate(ReferCandidateRequest request) {

        ReferralOffer offer = referralOfferRepository.findById(request.referralOfferId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(MessageConstants.REFERRAL_OFFER_NOT_FOUND, request.referralOfferId())));

        Candidate candidate =
                candidateRepository.findByEmailAndJobDetail_ReqId(
                        request.email(), offer.getReqId());

        JobDetail jobDetail = jobDetailRepository.findByReqId(offer.getReqId());
        String initialStage = getFirstStageName(offer.getId());

        boolean isNew = false;
        CandidateStatus oldStatus = null;

        if (candidate == null) {
            candidate = new Candidate();
            candidate.setEmail(request.email());
            candidate.setJobDetail(jobDetail);
            candidate.setCreatedDate(new Date());
            candidate.setReferrerId(request.referrerId());
            isNew = true;
        } else {
            oldStatus = CandidateStatus.valueOf(candidate.getStatus());
        }

        candidate.setName(request.name());
        candidate.setPhoneNumber(request.phone());
        candidate.setUpdatedDate(new Date());
        candidate.setDateReferred(new Date());
        candidate.setApplied(true);
        candidate.setStatus(CandidateStatus.PENDING.name());
        candidate.setStage(
                initialStage != null ? initialStage : CandidateStatus.PENDING.name()
        );

        if (candidate.getTrackingCode() == null || candidate.getTrackingCode().isBlank()) {
            String code = "RP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            candidate.setTrackingCode(code);
            candidate.setReferralLink(mayaBaseUrl + "?ref=" + code + "&req=" + offer.getReqId());
        }

        Candidate saved = candidateRepository.save(candidate);

        if (isNew || !journeyStageRepository.existsByCandidate_Id(saved.getId())) {
            initializeJourney(saved);
        }

        // ✅ AGGREGATE UPDATE
        if (isNew) {
            profileService.updateCandidateCounts(
                    saved,
                    oldStatus,
                    CandidateStatus.PENDING
            );
        }

        return saved;
    }

    private void initializeJourney(Candidate candidate) {
        Date now = new Date();
        for (int i = 0; i < DEFAULT_JOURNEY_STAGES.size(); i++) {
            String stageName = DEFAULT_JOURNEY_STAGES.get(i);
            String status = (i == 0) ? "Completed" : (i == 1 ? "On Process" : "Pending");
            CandidateJourneyStage stage = CandidateJourneyStage.builder()
                    .candidate(candidate)
                    .stageName(stageName)
                    .stageOrder(i + 1)
                    .status(status)
                    .completedDate(i == 0 ? now : null)
                    .createdDate(now)
                    .updatedDate(now)
                    .build();
            journeyStageRepository.save(stage);
        }
        recordActivity(candidate, "Candidate referred and Maya Bot link generated", "Completed");
    }

    private void recordActivity(Candidate candidate, String text, String status) {
        Date now = new Date();
        candidateActivityRepository.save(CandidateActivity.builder()
                .candidate(candidate)
                .activity(text)
                .status(status)
                .eventTime(now)
                .createdDate(now)
                .build());
    }

    private void recordTransactionHistory(Transactions tx) {
        Date now = new Date();
        TransactionHistory history = new TransactionHistory();
        history.setTransaction(tx);
        history.setReqId(tx.getReqId());
        history.setCandidateStage(tx.getCandidateStage());
        history.setCurrentMilestone(tx.getCurrentMilestone());
        history.setTotalAmount(tx.getTotalAmount());
        history.setPaidAmount(tx.getPaidAmount());
        history.setDueAmount(tx.getDueAmount());
        history.setLastTransactionDate(tx.getLastTransactionDate());
        history.setCreatedDate(now);
        history.setUpdatedDate(now);
        transactionHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public CandidateJourneyResponse getCandidateJourney(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + candidateId));

        List<CandidateJourneyStage> stageRows = journeyStageRepository.findByCandidate_IdOrderByStageOrderAsc(candidateId);
        List<JourneyStage> overview = stageRows.stream()
                .map(s -> new JourneyStage(s.getStageName(), s.getCompletedDate(), s.getStatus()))
                .toList();

        List<CandidateActivity> activityRows = candidateActivityRepository.findByCandidate_IdOrderByEventTimeDesc(candidateId);
        List<JourneyActivity> activities = activityRows.stream()
                .map(a -> new JourneyActivity(a.getActivity(), a.getEventTime(), a.getStatus()))
                .toList();

        if (overview.isEmpty()) {
            overview = DEFAULT_JOURNEY_STAGES.stream()
                    .map(name -> new JourneyStage(name, null, "Pending"))
                    .toList();
        }
        return new CandidateJourneyResponse(overview, activities);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCandidateFunnel(String reqId, String location, Date startDate, Date endDate) {
        Map<String, Object> totals = candidateRepository.countFunnelTotals(reqId, location, startDate, endDate);
        long totalReferrals = totals != null && totals.get("total_referrals") instanceof Number n ? n.longValue() : 0L;
        long totalApplied = totals != null && totals.get("total_applied") instanceof Number n ? n.longValue() : 0L;

        Map<String, Long> stageCounts = new HashMap<>();
        for (Map<String, Object> row : journeyStageRepository.countCompletedByStage(reqId, location, startDate, endDate)) {
            String stage = (String) row.get("stage");
            long count = row.get("count") instanceof Number n ? n.longValue() : 0L;
            stageCounts.put(stage, count);
        }

        List<Map<String, Object>> funnel = new ArrayList<>();
        funnel.add(Map.of(
                "stage", "Total referrals made",
                "count", totalReferrals,
                "percentage", totalReferrals > 0 ? 100 : 0
        ));
        funnel.add(Map.of(
                "stage", "Candidates applied",
                "count", totalApplied,
                "percentage", totalReferrals > 0 ? Math.round((totalApplied * 100.0) / totalReferrals) : 0
        ));

        for (String stage : DEFAULT_JOURNEY_STAGES) {
            if ("Referral Submission".equals(stage) || "Application".equals(stage)) continue;
            long count = stageCounts.getOrDefault(stage, 0L);
            funnel.add(Map.of(
                    "stage", stage,
                    "count", count,
                    "percentage", totalReferrals > 0 ? Math.round((count * 100.0) / totalReferrals) : 0
            ));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("reqId", reqId != null ? reqId : "All");
        response.put("location", location != null ? location : "All");
        response.put("startDate", startDate != null ? startDate : "N/A");
        response.put("endDate", endDate != null ? endDate : "N/A");
        response.put("funnel", funnel);
        return response;
    }


    // 🔸 Method: Track Milestones
    public void trackMilestonesForCandidate(Candidate candidate, ReferralOffer offer) {
        List<Milestone> stages = milestoneRepository.findByReferralOffer_IdOrderByStageOrderAsc(offer.getId());

        for (Milestone stage : stages) {
            boolean exists = candidateMilestoneRepository.existsByCandidate_IdAndMilestone_Id(candidate.getId(), stage.getId());
            if (!exists) {
                CandidateMilestone cm = new CandidateMilestone();
                cm.setCandidate(candidate);
                cm.setMilestone(stage);
                cm.setStatus(MilestoneStatus.PENDING.name());
                cm.setCreatedDate(new Date());
                cm.setUpdatedDate(new Date());
                candidateMilestoneRepository.save(cm);
            }
        }
    }

    @Transactional
    public void updateStatus(
            String reqId,
            Long candidateId,
            String milestoneStage,
            String candidateStatus,
            Date creditDate
    ) {

        Candidate candidate = fetchCandidate(reqId, candidateId);
        ReferralOffer offer = fetchOffer(candidate);

        CandidateStatus oldStatus =
                CandidateStatus.valueOf(candidate.getStatus());
        CandidateStatus newStatus =
                CandidateStatus.valueOf(candidateStatus);

        validateTransition(candidate, candidateStatus, milestoneStage);

        updateCandidateStatus(candidate, candidateStatus);

        profileService.updateCandidateCounts(
                candidate, oldStatus, newStatus
        );

        // 🔵 MILESTONE-only flow
        if (OfferSubType.MILESTONE.name()
                .equalsIgnoreCase(offer.getType())) {

            CandidateMilestone cm =
                    updateMilestoneProgress(candidate, offer, milestoneStage);

            if (cm != null) {
                applyMilestonePayout(cm);
            }
        }

        if (milestoneStage != null && !milestoneStage.isBlank()) {
            journeyStageRepository.findByCandidate_IdAndStageNameIgnoreCase(candidate.getId(), milestoneStage)
                    .ifPresent(stage -> {
                        stage.setStatus("Completed");
                        stage.setCompletedDate(new Date());
                        stage.setUpdatedDate(new Date());
                        journeyStageRepository.save(stage);
                    });
        }
        recordActivity(
                candidate,
                "Status updated to " + candidateStatus + (milestoneStage != null ? " (" + milestoneStage + ")" : ""),
                CandidateStatus.COMPLETED.name().equalsIgnoreCase(candidateStatus) ? "Completed" : "Updated"
        );

        // 🔴 FINAL PAYOUT (handles both SPOT_ON & MILESTONE)
        markPayoutEligibility(candidate, offer, candidateStatus, creditDate);
    }


    private void applyMilestonePayout(CandidateMilestone cm) {

        // 🔐 Only COMPLETED milestones can be paid
        if (!MilestoneStatus.COMPLETED.name().equals(cm.getStatus())) {
            return;
        }

        Milestone milestone = cm.getMilestone();
        Candidate candidate = cm.getCandidate();

        Transactions tx =
                transactionsRepository.findByCandidateIdAndReqId(
                        candidate.getId(),
                        candidate.getJobDetail().getReqId()
                );

        if (tx == null) {
            throw new IllegalStateException("Transactions not found for candidate");
        }

        // 💰 Amount comes from Milestone, applied via CandidateMilestone
        long stageAmount = milestone.getStageAmount().longValue();

        long dueAmount = parse(tx.getDueAmount());
        long paidAmount = parse(tx.getPaidAmount());

        if (stageAmount > dueAmount) {
            throw new IllegalStateException(
                    "Stage amount exceeds due amount");
        }

        // 🔄 Move money
        tx.setDueAmount(String.valueOf(dueAmount - stageAmount));
        tx.setPaidAmount(String.valueOf(paidAmount + stageAmount));
        tx.setLastTransactionDate(new Date());
        tx.setUpdatedDate(new Date());

        transactionsRepository.save(tx);
        recordTransactionHistory(tx);

        // ✅ Mark milestone as PAID
        cm.setStatus(MilestoneStatus.PAID.name());
        cm.setPayoutDate(new Date());
        cm.setUpdatedDate(new Date());

        candidateMilestoneRepository.save(cm);
    }

    private long parse(String value) {
        if (value == null || value.isBlank()) return 0L;
        return Long.parseLong(value);
    }


    private Candidate fetchCandidate(String reqId, Long candidateId) {
        Candidate c = candidateRepository
                .findByIdAndJobDetail_ReqIdAndApplied(candidateId, reqId, true);

        if (c == null) {
            throw new ResourceNotFoundException("Candidate not found");
        }
        return c;
    }

    private ReferralOffer fetchOffer(Candidate candidate) {
        ReferralOffer offer = referralOfferRepository
                .findByJobDetail(candidate.getJobDetail());

        if (offer == null) {
            throw new ResourceNotFoundException("Referral offer not found");
        }
        return offer;
    }

    private void validateTransition(
            Candidate candidate,
            String candidateStatus,
            String milestoneStage
    ) {
        if (CandidateStatus.COMPLETED.name().equals(candidate.getStatus())) {
            throw new IllegalStateException("Completed candidate cannot be updated");
        }

        if (CandidateStatus.COMPLETED.name().equals(candidateStatus)
                && milestoneStage != null) {
            throw new IllegalArgumentException(
                    "COMPLETED status cannot have milestone stage");
        }
    }

    private void updateCandidateStatus(Candidate candidate, String status) {
        candidate.setStatus(status);
        if ((CandidateStatus.COMPLETED.name().equalsIgnoreCase(status)
                || CandidateStatus.CREDITED.name().equalsIgnoreCase(status))
                && candidate.getHiredDate() == null) {
            candidate.setHiredDate(new Date());
        }
        candidate.setUpdatedDate(new Date());
        candidateRepository.save(candidate);
    }

    private CandidateMilestone updateMilestoneProgress(
            Candidate candidate,
            ReferralOffer offer,
            String stageName
    ) {
        if (stageName == null) return null;

        Milestone milestone = milestoneRepository
                .findByReferralOffer_IdAndStageNameIgnoreCase(
                        offer.getId(), stageName
                );

        if (milestone == null) {
            throw new IllegalArgumentException("Invalid milestone stage");
        }

        CandidateMilestone cm =
                candidateMilestoneRepository
                        .findByCandidate_IdAndMilestone_Id(
                                candidate.getId(), milestone.getId()
                        );

        if (cm == null) {
            cm = new CandidateMilestone();
            cm.setCandidate(candidate);
            cm.setMilestone(milestone);
            cm.setCreatedDate(new Date());
            cm.setStatus(MilestoneStatus.PENDING.name());
        }

        // 🔐 Idempotent: already completed
        if (MilestoneStatus.COMPLETED.name().equals(cm.getStatus())
                || MilestoneStatus.PAID.name().equals(cm.getStatus())) {
            return cm;
        }

        cm.setStatus(MilestoneStatus.COMPLETED.name());
        cm.setPassedDate(new Date());
        cm.setUpdatedDate(new Date());

        return candidateMilestoneRepository.save(cm);
    }


    private void markPayoutEligibility(
            Candidate candidate,
            ReferralOffer offer,
            String status,
            Date creditDate
    ) {
        if (!CandidateStatus.COMPLETED.name().equals(status)) return;

        Transactions tx =
                transactionsRepository.findByCandidateIdAndReqId(
                        candidate.getId(),
                        candidate.getJobDetail().getReqId()
                );

        if (tx == null) {
            throw new IllegalStateException("Transactions not found");
        }

        // 🟢 SPOT_ON = one-time full payout
        if (OfferSubType.SPOT_ON.name()
                .equalsIgnoreCase(offer.getOfferType())) {

            long totalAmount = parse(tx.getTotalAmount());

            tx.setPaidAmount(String.valueOf(totalAmount));
            tx.setDueAmount("0");
        }

        // 🟡 MILESTONE = money already moved, just mark completion
        tx.setCandidateStage(CandidateStatus.COMPLETED.name());
        tx.setLastTransactionDate(creditDate);
        tx.setUpdatedDate(new Date());

        transactionsRepository.save(tx);
    }


    // 🔸 Method: Get First Stage Name for Setting Candidate.stage
    private String getFirstStageName(Long referralOfferId) {
        List<Milestone> milestones = milestoneRepository.findByReferralOffer_IdOrderByStageOrderAsc(referralOfferId);
        return milestones.isEmpty() ? DefaultValues.NO_VALUE : milestones.get(0).getStageName();
    }


    public Map<String, Object> getCandidateStatusDetail(Long candidateId) {
        Candidate candidate = Optional.ofNullable(candidateRepository.findByIdAndAppliedTrue(candidateId))
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.CANDIDATE_NOT_FOUND));

        Map<String, Object> response = payoutService.buildFullCandidateResponse(candidate, DefaultValues.PAYOUT);
        return response;
    }



    public List<ReferralStatsResponse> getReferralsByDate(Long employeeId, Date startDate, Date endDate) {

        List<ReferralStatsResponse> TotalReferrals = new ArrayList<>();
        List<Map<String, Object>> result = candidateRepository.getReferralsByDate(employeeId,startDate,endDate);


        for (Map<String, Object> row : result) {
            Date ReferDate = (Date) row.get("date_referred");  // alias in SQL
            Long total = ((Number) row.get("total")).longValue();
            Long completed = ((Number) row.get("completed")).longValue();
            Long pending = ((Number) row.get("pending")).longValue();
            Long rejected = ((Number) row.get("rejected")).longValue();

            ReferralStatsResponse data = new ReferralStatsResponse(ReferDate,total,completed,pending,rejected);
            TotalReferrals.add(data);
        }

        return TotalReferrals;
    }


    public List<PayoutStatResponse> getPayoutsByDate(Long employeeId, Date startDate, Date endDate) {

        List<PayoutStatResponse> TotalPayouts = new ArrayList<>();
        List<Map<String, Object>> result = candidateRepository.getReferralEarningsByDate(employeeId,startDate,endDate);


        for (Map<String, Object> row : result) {
            Date ReferDate = (Date) row.get("date_referred");  // alias in SQL
            Long overall = ((Number) row.get("overall_amount")).longValue();
            Long credit = ((Number) row.get("credit_amount")).longValue();
            Long pending = ((Number) row.get("pending_amount")).longValue();
            Long potential = ((Number) row.get("potential_earning")).longValue();

            PayoutStatResponse data = new PayoutStatResponse(ReferDate,overall,credit,pending,potential);
            TotalPayouts.add(data);
        }

        return TotalPayouts;
    }

    public List<CandidateApplied> getCandidateStatByDate(String reqId , String location, Date startDate, Date endDate) {

        List<CandidateApplied> TotalCandidates = new ArrayList<>();
        List<Map<String, Object>> result = candidateRepository.getCandidatesAppliedPerDayForRecruiter(reqId,location,startDate,endDate);


        for (Map<String, Object> row : result) {
            Date ReferDate = (Date) row.get("date_referred");
            Long candidates = ((Number) row.get("total_applied")).longValue();
            CandidateApplied data = new CandidateApplied(ReferDate,candidates);
            TotalCandidates.add(data);
        }

        return TotalCandidates;
    }


    @Transactional(readOnly = true)
    public PagedResponse<CandidatePayoutResponse> getCandidatesWithDetails(
            Long employeeId,
            String PayoutStatus,
            String country,
            String searchValue,
            String program,
            Date startDate,
            Date endDate,
            int page,
            int size,
            String sortBy,
            boolean ascending
    ) {

        Pageable pageable = PageRequest.of(
                page, size, ascending ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy
        );

        // 1️⃣ Fetch filtered candidates
        Specification<Candidate> candidatePage = CandidateSpecification.withFilters(null, country,null, searchValue, startDate,endDate,employeeId,program,null,null,null,PayoutStatus,null,"PROMOTIONAL");

        // 🧠 Define DTO → field extractors for in-memory sorting
        Map<String, Function<CandidatePayoutResponse, Comparable>> fieldExtractors = Map.of(
                "amountEarned", CandidatePayoutResponse::amountEarned,
                "candidateName", CandidatePayoutResponse::candidateName,
                "email", CandidatePayoutResponse::email,
                "pendingStage", CandidatePayoutResponse::pendingStage,
                "type", CandidatePayoutResponse::type,
                "completedStage", CandidatePayoutResponse::completedStage,
                "country", CandidatePayoutResponse::country,
                "payoutStatus", CandidatePayoutResponse::payoutStatus,
                "dateProcessed", CandidatePayoutResponse::dateProcessed
        );

        // ✅ Use the generic dynamic sorting utility
        Page<CandidatePayoutResponse> resultPage = dynamicSortUtil.fetchWithConditionalSorting(
                candidateRepository,
                candidatePage,
                pageable,
                Candidate.class,
                this::mapCandidateToDTO,
                fieldExtractors,
                candidateSortHelper
        );

        String effectiveSortBy = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getProperty()
                : "createdDate";

        String sortDirection = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getDirection().name()
                : "DESC";



        // 3️⃣ Build paginated response
        return new PagedResponse<>(
                resultPage.getContent(),
                resultPage.getNumber() + 1,
                resultPage.getTotalPages(),
                resultPage.getTotalElements(),
                effectiveSortBy,
                sortDirection
        );
    }

    /**
     * Maps Candidate entity to CandidatePayoutResponse by fetching related tables manually
     */
    private CandidatePayoutResponse mapCandidateToDTO(Candidate candidate) {

        // Fetch ReferralOffer
        ReferralOffer offer = referralOfferRepository.findByJobDetail(candidate.getJobDetail());

        // Fetch Transactions
        Transactions txn = transactionsRepository.findByCandidateIdAndReqId(candidate.getId(), candidate.getJobDetail().getReqId());

        String payoutStatus = null;
        Integer pendingStage = null;
        Integer completedStage = null;
        String type = null;
        Double amountEarned = txn != null ? Double.valueOf(txn.getPaidAmount()) : 0.0;
        Date dateProcessed = (txn != null) ? txn.getLastTransactionDate() : null;

        if (offer != null) {
            String offerType = offer.getType(); // NONE / SPOT_ON / MILESTONE

            if (OfferSubType.MILESTONE.name().equalsIgnoreCase(offerType)) {
                // Fetch milestones for offer
                List<Milestone> milestones = milestoneRepository.findByReferralOffer_IdOrderByStageOrderAsc(offer.getId());

                // Fetch candidate milestones
                List<CandidateMilestone> candidateMilestones = candidateMilestoneRepository.findByCandidate_Id(candidate.getId());

                completedStage = (int) candidateMilestones.stream()
                        .filter(cm -> "COMPLETED".equalsIgnoreCase(cm.getStatus()))
                        .count();

                pendingStage = milestones.size() - completedStage;

                payoutStatus = (pendingStage==0)?"COMPLETED":"PENDING";
                type =OfferSubType.MILESTONE.name();

            } else if(OfferSubType.SPOT_ON.name().equalsIgnoreCase(offerType)) { // NONE or SPOT_ON
                double paidAmount = 0.0;
                if (txn != null && txn.getPaidAmount() != null && !txn.getPaidAmount().isEmpty()) {
                    try {
                        paidAmount = Double.parseDouble(txn.getPaidAmount());
                    } catch (NumberFormatException e) {
                        paidAmount = 0.0; // fallback if parsing fails
                    }
                }

                type =OfferSubType.SPOT_ON.name();

                payoutStatus = (paidAmount > 0) ? "COMPLETED" : "PENDING";
                pendingStage = 0;
                completedStage = 0;
            } else{
                double paidAmount = 0.0;
                if (txn != null && txn.getPaidAmount() != null && !txn.getPaidAmount().isEmpty()) {
                    try {
                        paidAmount = Double.parseDouble(txn.getPaidAmount());
                    } catch (NumberFormatException e) {
                        paidAmount = 0.0; // fallback if parsing fails
                    }
                }

                payoutStatus = (paidAmount > 0) ? "COMPLETED" : "PENDING";
                pendingStage = 0;
                completedStage = 0;
                type =OfferSubType.NONE.name();

            }
        } else {
            payoutStatus = "PENDING";
            pendingStage = 0;
            completedStage = 0;
        }

        return new CandidatePayoutResponse(
                candidate.getId(),
                candidate.getName(),
                candidate.getEmail(),
                candidate.getLocation(),
                type,
                payoutStatus,
                amountEarned,
                pendingStage,
                completedStage,
                dateProcessed
        );
    }


    public List<PayoutSummaryResponse> getPayoutSummaryByDate(String country, Date startDate, String position, Date endDate) {
        List<PayoutSummaryResponse> listOfSummary = new ArrayList<>();

        String[] types = {"SPOT_ON", "MILESTONE"};

        for (String type : types) {
            Map<String, Object> summary = candidateRepository.getReferralSummary(type, country, position, startDate, endDate);
            if (summary != null && !summary.isEmpty()) {
                listOfSummary.add(new PayoutSummaryResponse(
                        type,
                        getLong(summary, "type_candidates"),
                        getDouble(summary, "type_percentage"),
                        getLong(summary, "hired_candidates"),
                        getDouble(summary, "hired_percentage"),
                        getDouble(summary, "total_referral_amount"),
                        getDouble(summary, "pending_amount"),
                        getDouble(summary, "total_percentage")
                ));
            }
        }

        return listOfSummary;
    }

    private long getLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    private double getDouble(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).doubleValue() : 0.0;
    }


    @Transactional(readOnly = true)
    public PagedResponse<CandidateUnifiedResponse> getCandidates(
            Long employeeId,
            String viewType,
            int page,
            int size,
            String sortBy,
            boolean ascending,
            String stage,
            Date referredDate,
            String location,
            String program,
            String amount,
            Date creditDate,
            String creditStatus,
            String search,
            String status
    ) {
        Pageable pageable = PageRequest.of(page, size, ascending ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);

        Double amt = amount != null ? Double.parseDouble(amount) : 0.0;

        Specification<Candidate> spec = CandidateSpecification.withFilters(
                status, location, null, search, null, null, employeeId, program, stage, referredDate, amt, creditStatus, creditDate,null
        );

        // 🧠 Define DTO → field extractors for in-memory sorting
        Map<String, Function<CandidateUnifiedResponse, Comparable>> fieldExtractors = Map.of(
                "position", CandidateUnifiedResponse::position,
                "referrerName", CandidateUnifiedResponse::referrerName,
                "paidAmount", CandidateUnifiedResponse::paidAmount,
                "pendingAmount", CandidateUnifiedResponse::pendingAmount,
                "creditDate", CandidateUnifiedResponse::creditDate,
                "paymentStatus", CandidateUnifiedResponse::paymentStatus,
                "status", CandidateUnifiedResponse::status,
                "currentStage", CandidateUnifiedResponse::currentStage,
                "referralTypeStatus",CandidateUnifiedResponse::referralTypeStatus
        );

        // ✅ Use the generic dynamic sorting utility
        Page<CandidateUnifiedResponse> resultPage = dynamicSortUtil.fetchWithConditionalSorting(
                candidateRepository,
                spec,
                pageable,
                Candidate.class,
                c -> mapCandidateToUnifiedResponse(
                        c,
                        referralOfferRepository.findByJobDetail(c.getJobDetail()),
                        jobDetailRepository.findByReqId(c.getJobDetail().getReqId()),
                        transactionsRepository.findByCandidateId(c.getId()),
                        viewType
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

        return new PagedResponse<>(
                resultPage.getContent(),
                resultPage.getNumber() + 1,
                resultPage.getTotalPages(),
                resultPage.getTotalElements(),
                effectiveSortBy,
                sortDirection
        );
    }

    private CandidateUnifiedResponse mapCandidateToUnifiedResponse(
            Candidate c,
            ReferralOffer offer,
            JobDetail job,
            Transactions txn,
            String viewType
    ) {
        String status;
        if (CandidateStatus.COMPLETED.name().equalsIgnoreCase(c.getStatus())) status = "Hired";
        else if (CandidateStatus.REJECTED.name().equalsIgnoreCase(c.getStatus()) || CandidateStatus.CANCELLED.name().equalsIgnoreCase(c.getStatus())) status = "Rejected";
        else status = CandidateStatus.PENDING.name();

        String referralTypeStatus = offer.getOfferType() + " - " + offer.getType();;
        String currentStage = null;
        String paymentStatus = null;
        Double paidAmount = null;
        Double pendingAmount = null;
        Date creditDate = null;

        if ("referral".equalsIgnoreCase(viewType) || "tracker".equalsIgnoreCase(viewType)) {
            currentStage = c.getStage();
        } else if ("credit".equalsIgnoreCase(viewType)) {
            paidAmount = txn != null ? Double.valueOf(txn.getPaidAmount()) : 0.0;
            pendingAmount = txn != null ? Double.valueOf(txn.getDueAmount()) : 0.0;
            creditDate = txn != null ? txn.getLastTransactionDate() : null;
            paymentStatus = txn != null && txn.getLastTransactionDate() != null ? CandidateStatus.CREDITED.name() : CandidateStatus.PENDING.name();
        }

        Optional<Employee> employeeOptional = employeeRepository.findById(c.getReferrerId());

        Employee emp = null;

        if(employeeOptional.isPresent()){
            emp = employeeOptional.get();
        }

        assert emp != null;
        return new CandidateUnifiedResponse(
                c.getId(),
                offer.getId(),
                c.getName(),
                c.getEmail(),
                c.getLocation(),
                job != null ? job.getPosition() : null, // <-- changed from job.getPosition()
                emp.getName(),
                referralTypeStatus,
                currentStage,
                status,
                c.getCreatedDate(),
                paidAmount,
                pendingAmount,
                creditDate,
                paymentStatus
        );
    }






}
