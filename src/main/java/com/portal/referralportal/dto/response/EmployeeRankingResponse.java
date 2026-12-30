package com.portal.referralportal.dto.response;

import java.math.BigDecimal;

public record EmployeeRankingResponse(Long rank,
                                      String reqId,
                                      String employeeName,
                                      String country,
                                      String email,
                                      Integer referralsMade,
                                      Integer referralsHired,
                                      BigDecimal incentiveEarned) {
}
