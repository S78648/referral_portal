package com.portal.referralportal.service;

import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.repository.CandidateRepository;
import com.portal.referralportal.repository.JobDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobDetailServiceTest {

    @Mock private JobDetailRepository jobDetailRepository;
    @Mock private CandidateRepository candidateRepository;

    private JobDetailService jobDetailService;

    @BeforeEach
    void setUp() {
        jobDetailService = new JobDetailService(jobDetailRepository, candidateRepository);
    }

    @Test
    void getDescription_returnsStoredDescriptionWhenPresent() {
        JobDetail job = new JobDetail();
        job.setReqId("REQ-100");
        job.setDescription("Custom stored job description.");
        when(jobDetailRepository.findByReqId("REQ-100")).thenReturn(job);

        assertEquals("Custom stored job description.", jobDetailService.getDescription("REQ-100"));
    }

    @Test
    void getDescription_fallsBackWhenStoredDescriptionIsBlank() {
        JobDetail job = new JobDetail();
        job.setReqId("REQ-101");
        job.setPosition("Engineer");
        job.setDescription("   ");
        when(jobDetailRepository.findByReqId("REQ-101")).thenReturn(job);

        String desc = jobDetailService.getDescription("REQ-101");
        assertTrue(desc.contains("Engineer"));
    }

    @Test
    void getDescription_returnsEmptyWhenJobMissing() {
        when(jobDetailRepository.findByReqId("REQ-MISSING")).thenReturn(null);
        assertEquals("", jobDetailService.getDescription("REQ-MISSING"));
    }
}
