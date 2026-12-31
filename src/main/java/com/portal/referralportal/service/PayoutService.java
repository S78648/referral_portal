package com.portal.referralportal.service;

import com.portal.referralportal.dto.response.ReferralOfferResponse;
import com.portal.referralportal.enums.CandidateStatus;
import com.portal.referralportal.enums.MilestoneStatus;
import com.portal.referralportal.enums.OfferSubType;
import com.portal.referralportal.dto.response.BalanceResponse;
import com.portal.referralportal.model.*;
import com.portal.referralportal.repository.*;
import com.portal.referralportal.util.DefaultValues;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PayoutService {


    private final DailyPayoutAuditRepository dailyPayoutAuditRepository;
    private final CandidateRepository candidateRepository;
    private final ReferralOfferRepository referralOfferRepository;
    private final MilestoneRepository milestoneRepository;
    private final CandidateMilestoneRepository candidateMilestoneRepository;
    private final JobDetailRepository jobDetailRepository;
    private final TransactionsRepository transactionsRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;
    private final ReferralOfferService referralOfferService;

    public PayoutService(DailyPayoutAuditRepository dailyPayoutAuditRepository, CandidateRepository candidateRepository, ReferralOfferRepository referralOfferRepository, MilestoneRepository milestoneRepository, CandidateMilestoneRepository candidateMilestoneRepository, JobDetailRepository jobDetailRepository, TransactionsRepository transactionsRepository, TransactionHistoryRepository transactionHistoryRepository, ReferralOfferService referralOfferService) {
        this.dailyPayoutAuditRepository = dailyPayoutAuditRepository;
        this.candidateRepository = candidateRepository;
        this.referralOfferRepository = referralOfferRepository;
        this.milestoneRepository = milestoneRepository;
        this.candidateMilestoneRepository = candidateMilestoneRepository;
        this.jobDetailRepository = jobDetailRepository;
        this.transactionsRepository = transactionsRepository;
        this.transactionHistoryRepository = transactionHistoryRepository;
        this.referralOfferService = referralOfferService;
    }

    public List<TransactionHistory> getTransactionHistoryForCandidate(Long candidateId) {
        return transactionHistoryRepository.findByTransaction_Candidate_IdOrderByCreatedDateDesc(candidateId);
    }

    public List<DailyPayoutAudit> getAllPayoutAudits() {
        return dailyPayoutAuditRepository.findAll();
    }

    public BalanceResponse calculateEmployeeBalance(Long employeeId) {
        List<Transactions> transactions = transactionsRepository.findByEmployeeId(employeeId);

        BigDecimal currentBalance = BigDecimal.ZERO;
        BigDecimal pendingBalance = BigDecimal.ZERO;
        BigDecimal totalBalance = BigDecimal.ZERO;

        for (Transactions txn : transactions) {
            currentBalance = currentBalance.add(safeParse(txn.getPaidAmount()));
            pendingBalance = pendingBalance.add(safeParse(txn.getDueAmount()));
            totalBalance = totalBalance.add(safeParse(txn.getTotalAmount()));
        }

        Transactions lastTransaction = transactionsRepository
                .findAllByEmployeeIdOrderByTransactionDateDesc(employeeId)
                .stream()
                .findFirst()
                .orElse(null);

        BigDecimal lastPaidAmount = lastTransaction != null
                ? safeParse(lastTransaction.getPaidAmount())
                : BigDecimal.ZERO;

        return new BalanceResponse(currentBalance, pendingBalance, totalBalance, lastPaidAmount);
    }

    private BigDecimal safeParse(String value) {
        if (value == null || value.isBlank()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount format: " + value, e);
        }
    }



    public Map<String, Object> buildFullCandidateResponse(Candidate candidate, String type) {
        ReferralOffer offer = referralOfferRepository.findByJobDetail(candidate.getJobDetail());
        JobDetail job = jobDetailRepository.findByReqId(offer.getReqId());

        // ✅ Start with candidate + offer + job basic info
        Map<String, Object> response = buildBaseCandidateDetail(candidate, offer, job);

        // ✅ Add referral offer response details (from getReferralOffer)
        ReferralOfferResponse offerResponse = referralOfferService.getReferralOffer(offer);
        response.put("referralOfferDetails", offerResponse);

        // ✅ Add transaction & payout details
        Transactions txn = transactionsRepository.findByCandidateIdAndReqId(candidate.getId(), candidate.getJobDetail().getReqId());

        if (OfferSubType.SPOT_ON.name().equalsIgnoreCase(offer.getType())) {
            addSpotOnPaymentDetails(response, offer, txn);
        } else if (OfferSubType.MILESTONE.name().equalsIgnoreCase(offer.getType())) {
            addMilestonePaymentDetails(response, offer, candidate, txn);
        }

        return response;
    }





    private Map<String, Object> buildBaseCandidateDetail(Candidate candidate, ReferralOffer offer, JobDetail job) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("candidateId", candidate.getId());
        response.put("candidateName", candidate.getName());
        response.put("position", job != null ? job.getPosition() : null);
        response.put("reqId", candidate.getJobDetail().getReqId());
        response.put("referralOfferId", offer.getId());
        response.put("offerType", offer.getOfferType());
        response.put("type", offer.getType());
        response.put("candidateStatus", candidate.getStatus());
        response.put("candidateEmail",candidate.getEmail());
        response.put("candidatePhone",candidate.getPhoneNumber());
        response.put("referDate",candidate.getDateReferred());
        response.put("dateOfHired", candidate.getHiredDate());
        return response;
    }

    private void addSpotOnPaymentDetails(Map<String, Object> response, ReferralOffer offer, Transactions txn) {
        response.put("amount", offer.getAmount().toString());
        response.put("paymentStatus", txn != null && txn.getLastTransactionDate() != null ? CandidateStatus.CREDITED : CandidateStatus.PENDING);
        response.put("paymentDate", txn != null && txn.getLastTransactionDate() != null ? txn.getLastTransactionDate().toString() : null);
    }

    private void addMilestonePaymentDetails(Map<String, Object> response, ReferralOffer offer, Candidate candidate, Transactions txn) {
        response.put("totalAmount", txn != null ? txn.getTotalAmount() : DefaultValues.ZERO_AMOUNT);
        response.put("paidAmount", txn != null ? txn.getPaidAmount() : DefaultValues.ZERO_AMOUNT);
        response.put("dueAmount", txn != null ? txn.getDueAmount() : DefaultValues.ZERO_AMOUNT);

        List<Milestone> milestones = milestoneRepository.findByReferralOffer_IdOrderByStageOrderAsc(offer.getId());
        List<CandidateMilestone> candidateStages = candidateMilestoneRepository.findByCandidate_Id(candidate.getId());

        List<Map<String, Object>> milestoneList = milestones.stream()
                .map(m -> buildMilestoneStageMap(m, candidateStages))
                .collect(Collectors.toList());

        response.put("milestones", milestoneList);
    }

    private Map<String, Object> buildMilestoneStageMap(Milestone milestone, List<CandidateMilestone> candidateStages) {
        Map<String, Object> stageMap = new LinkedHashMap<>();
        stageMap.put("stage", milestone.getStageName());
        stageMap.put("amount", milestone.getStageAmount().toString());

        CandidateMilestone cm = candidateStages.stream()
                .filter(cms -> cms.getMilestone().getId().equals(milestone.getId()))
                .findFirst()
                .orElse(null);

        String status = cm != null && MilestoneStatus.COMPLETED.name().equalsIgnoreCase(cm.getStatus()) ? CandidateStatus.CREDITED.name()
                : cm != null && MilestoneStatus.CANCELLED.name().equalsIgnoreCase(cm.getStatus()) ? CandidateStatus.CANCELLED.name()
                : CandidateStatus.PENDING.name();

        stageMap.put("paymentStatus", status);
        stageMap.put("paymentDate", cm != null && cm.getPayoutDate() != null ? cm.getPayoutDate().toString() : null);

        return stageMap;
    }



}
