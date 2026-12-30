package com.portal.referralportal.dto.response;

import java.util.Date;

public record CandidateDetailResponse(Long candidateId,
                                      String name,
                                      String email,
                                      String position,
                                      String type,
                                      String subType,
                                      String PendingAmount,
                                      String CreditedAmount,
                                      Date hiredDate,
                                      String phoneNumber,
                                      String status,
                                      String referrerName) {
}
