package com.portal.referralportal.dto.response;

import java.util.Date;

public record CandidatePayoutResponse(Long candidateId,
                                      String candidateName,
                                      String email,
                                      String country,
                                      String type,
                                      String payoutStatus,// NONE/SPOT_ON -> COMPLETED/PENDING, MILESTONE -> based on stages
                                      Double amountEarned,      // from transactions.paidAmount
                                      Integer pendingStage,     // only for milestone offers
                                      Integer completedStage,
                                      Date dateProcessed // only for milestone offers
) {}
