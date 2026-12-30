package com.portal.referralportal.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "ReferralOffer")
public class ReferralOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "req_id")
    private String reqId;

    @Column(name = "offer_type")
    private String offerType;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "type")
    private String type;

    @Temporal(TemporalType.DATE)
    @Column(name = "start_date")
    private Date startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "end_date")
    private Date endDate;

    // 🔹 Many-to-1 relationship with Recruiter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruiter_id", referencedColumnName = "id")
    private Recruiter recruiter;

    // 🔹 1-to-1 relationship with JobDetail
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "req_id", referencedColumnName = "req_id", insertable = false, updatable = false)
    private JobDetail jobDetail;

    // 🔹 many-to-1 relationship with Merchandise(TV,AC,Machine etc)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchandise_id", referencedColumnName = "id")
    private Merchandise merchandise;

    @Column(name="time_period")
    private Long timePeriod;

    @Column(name = "program_name")
    private String programName;

    @Column(name = "incentive_type")
    private String incentiveType;

    @Column(name = "status")
    private String status;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;

    @Column(name = "merchandise_eligibility_period")
    private Long merchandiseEligibilityPeriod;
}
