package com.portal.referralportal.service;


import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.custom.Requisition;
import com.portal.referralportal.dto.request.JobDetailRequest;
import com.portal.referralportal.dto.response.JobDetailResponse;
import com.portal.referralportal.model.JobDetail;
import com.portal.referralportal.repository.CandidateRepository;
import com.portal.referralportal.repository.JobDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class JobDetailService {

    private final JobDetailRepository jobDetailRepository;
    private final CandidateRepository candidateRepository;

    public JobDetailService(JobDetailRepository jobDetailRepository, CandidateRepository candidateRepository) {
        this.jobDetailRepository = jobDetailRepository;
        this.candidateRepository = candidateRepository;
    }

    public JobDetail createJobOffer(JobDetailRequest request) {
        JobDetail jobDetail = new JobDetail();
        jobDetail.setReqId(request.reqId());
        jobDetail.setJobName(request.jobName());
        jobDetail.setLocation(request.location());
        jobDetail.setCountry(request.country());
        jobDetail.setJobMode(request.jobMode());         // Remote / Onsite / Hybrid
        jobDetail.setJobType(request.jobType());         // Full-time / Part-time
        jobDetail.setPosition(request.position());
        jobDetail.setSalaryMin(request.salaryMin());
        jobDetail.setSalaryMax(request.salaryMax());
        jobDetail.setDescription(request.description());
        jobDetail.setCreatedDate(new Date());
        jobDetail.setUpdatedDate(new Date());
        return jobDetailRepository.save(jobDetail);
    }


//    public PagedResponse<JobDetailResponse> getAllJobOffers(String reqId, String location,String search, Pageable pageable) {
//        Page<JobDetail> pageResult;
//
//        if (reqId == null && location == null && search ==null) {
//            pageResult = jobDetailRepository.findAll(pageable);
//        } else if (reqId != null && location == null) {
//            pageResult = jobDetailRepository.findByReqId(reqId, pageable);
//        } else if (reqId == null) {
//            pageResult = jobDetailRepository.findByLocation(location, pageable);
//        } else {
//            pageResult = jobDetailRepository.findByReqIdAndLocation(reqId, location, pageable);
//        }
//
//        List<JobDetailResponse> content = pageResult.getContent().stream()
//                .map(job -> new JobDetailResponse(job, "")) // description left empty
//                .toList();
//         return new PagedResponse<>(
//                content,
//                pageResult.getNumber(),
//                pageResult.getTotalPages(),
//                pageResult.getTotalElements(),"",""
//        );
//    }

    @Transactional(readOnly = true)
    public PagedResponse<JobDetailResponse> getAllJobOffers(String reqId, String location, String search, Pageable pageable) {
        Page<JobDetail> pageResult = jobDetailRepository.searchJobs(reqId, location, search, pageable);

        List<JobDetailResponse> content = pageResult.getContent().stream()
                .map(job -> {
                    String description = (job.getDescription() != null && !job.getDescription().isBlank())
                            ? job.getDescription()
                            : generateDummyDescription(job);
                    return new JobDetailResponse(job, description);
                })
                .toList();


        return new PagedResponse<>(
                content,
                pageResult.getNumber(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements(),
                "",
                ""
        );
    }

    public String getDescription(String reqId){
        JobDetail job = jobDetailRepository.findByReqId(reqId);
        if (job == null) {
            return "";
        }
        return (job.getDescription() != null && !job.getDescription().isBlank())
                ? job.getDescription()
                : generateDummyDescription(job);
    }


    public String generateDummyDescription(JobDetail job) {
        String jobName = job.getPosition() != null ? job.getPosition() : "Professional";
        String location = job.getLocation() != null ? job.getLocation() : "our global office";
        String jobType = job.getJobType() != null ? job.getJobType() : "Full-time";
        String jobMode = job.getJobMode() != null ? job.getJobMode() : "On-site";

        return "Position Overview:\n" +
                "The " + jobName + " will play a key role in delivering exceptional results and ensuring a positive experience for our clients. " +
                "This role involves communication, problem-solving, and collaboration with cross-functional teams.\n\n" +

                "Roles & Responsibilities:\n" +
                "• Handle assigned tasks efficiently and with attention to detail.\n" +
                "• Collaborate with team members to achieve performance goals.\n" +
                "• Maintain professional communication with internal and external stakeholders.\n" +
                "• Contribute to process improvement and team success.\n" +
                "• Ensure all work adheres to quality and compliance standards.\n\n" +

                "Qualifications & Skills:\n" +
                "• Minimum 1 year of relevant experience (BPO experience preferred).\n" +
                "• Strong communication and interpersonal skills.\n" +
                "• Ability to multitask and work in a fast-paced environment.\n" +
                "• Basic proficiency in Microsoft Office tools.\n" +
                "• Excellent problem-solving and analytical thinking.\n\n" +

                "Work Details:\n" +
                "• Location: " + location + "\n" +
                "• Job Type: " + jobType + "\n" +
                "• Job Mode: " + jobMode + "\n" ;
    }



    public List<String> getJobNames() {
        return jobDetailRepository.findAllJobNames();
    }

    public List<Requisition> getReqIds() {
        return jobDetailRepository.findUniquePositionsWithAnyReqId();
    }


    public List<String> getLocations() {
        return candidateRepository.findAllLocations();
    }

    public List<String> getStageName(){
        return candidateRepository.findAllStages();
    };

}
