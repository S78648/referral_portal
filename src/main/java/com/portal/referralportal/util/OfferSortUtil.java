package com.portal.referralportal.util;

import org.springframework.data.domain.*;

public class OfferSortUtil {

    public static Pageable applySorting(Pageable pageable, String amountOption) {
        if ("highest".equalsIgnoreCase(amountOption)) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "amount"));
        } else if ("lowest".equalsIgnoreCase(amountOption)) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.ASC, "amount"));
        }
        return pageable;
    }
}
