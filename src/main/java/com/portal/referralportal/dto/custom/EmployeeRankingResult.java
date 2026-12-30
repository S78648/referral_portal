package com.portal.referralportal.dto.custom;

import com.portal.referralportal.dto.response.EmployeeRankingResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public class EmployeeRankingResult {
    private List<EmployeeRankingResponse> topThree;
    private Page<EmployeeRankingResponse> pagedResult;

    public EmployeeRankingResult(List<EmployeeRankingResponse> topThree, Page<EmployeeRankingResponse> pagedResult) {
        this.topThree = topThree;
        this.pagedResult = pagedResult;
    }

    // getters / setters
    public List<EmployeeRankingResponse> getTopThree() { return topThree; }
    public void setTopThree(List<EmployeeRankingResponse> topThree) { this.topThree = topThree; }
    public Page<EmployeeRankingResponse> getPagedResult() { return pagedResult; }
    public void setPagedResult(Page<EmployeeRankingResponse> pagedResult) { this.pagedResult = pagedResult; }
}

