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
@Table(name = "milestone")
public class Milestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MANY milestones → ONE referral offer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_offer_id", nullable = false)
    private ReferralOffer referralOffer;

    @Column(name = "stage_name")
    private String stageName;

    @Column(name = "stage_amount")
    private Double stageAmount;

    @Column(name = "stage_order")
    private Integer stageOrder;   // ⚠️ should be numeric, not String

    @Column(name = "merchandise_id")
    private Long merchandiseId;

    @Column(name = "merchandise_eligibility_period")
    private Long merchandiseEligibilityPeriod;

    @Column(name = "incentive_type")
    private String incentiveType;

    @Column(name = "created_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdDate;

    @Column(name = "updated_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedDate;
}


