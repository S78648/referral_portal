package com.portal.referralportal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;


@Getter
@Setter
@Entity
@Table(name = "JobDetail")
public class JobDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "req_id", unique = true, nullable = false)
    private String reqId; // Keep as column, will be referenced by Candidate

    @Column(name = "job_name")
    private String jobName;

    @Column(name = "location")
    private String location;

    @Column(name="country")
    private String country;

    @Column(name = "job_mode")
    private String jobMode;

    @Column(name = "job_type")
    private String jobType;

    @Column(name = "position")
    private String position;

    @Column(name = "job_positions")
    private String jobPositions;

    @Column(name = "salary_min")
    private Double salaryMin;

    @Column(name = "salary_max")
    private Double salaryMax;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;
}
