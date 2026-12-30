package com.portal.referralportal.dto.response;

public record EmployeeUnifiedResponse( Long employeeId,
                                       String employeeName,
                                       String email,
                                       String country,
                                       String phone,
                                       String role,
                                       Long creditedAmount,
                                       Long pendingAmount,
                                       Long totalReferralsMade,
                                       Long successfulReferrals,
                                       Long declineReferrals,
                                       Long processReferrals,
                                       Long incentiveEarned,
                                       Double  lastTransactionCredit,
                                       Long totalRevenueToDate) {
}
