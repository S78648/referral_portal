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
@Table(name = "Candidate")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email")
    private String email;

    @Column(name="name")
    private String name;

    @Column(name="phone_number")
    private String phoneNumber;

    @Temporal(TemporalType.DATE)
    @Column(name = "date_referred")
    private Date dateReferred;

    @Temporal(TemporalType.DATE)
    @Column(name = "hired_date")
    private Date hiredDate;

    @Column(name = "tracking_code", length = 100)
    private String trackingCode;

    @Column(name = "referral_link", length = 500)
    private String referralLink;

    @Column(name = "applied")
    private Boolean applied;

    @Column(name = "stage")
    private String stage;

    @Column(name = "status")
    private String status;

    @Column(name = "location")
    private String location;

    @Column(name = "referrer_id")
    private Long referrerId;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;

    // Many candidates can apply to one job
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "req_id", referencedColumnName = "req_id", nullable = false)
    private JobDetail jobDetail;
}
