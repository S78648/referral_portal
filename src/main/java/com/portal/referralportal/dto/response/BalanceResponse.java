package com.portal.referralportal.dto.response;

import java.math.BigDecimal;

public record BalanceResponse(
        BigDecimal creditBalance,
        BigDecimal pendingBalance,
        BigDecimal totalRevenueBalance,
        BigDecimal lastTransaction
) {}
