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
@Table(name = "Employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name="country")
    private String country;

    @Column(name = "position")
    private String position;

    @Column(name="mobile_number")
    private String mobileNumber;

    @Column(name="profile_pic")
    private String profilePic;

    @Column(name = "language")
    private String language;

    @Column(name = "total_referrals")
    private Long totalReferrals;

    @Column(name = "total_hired")
    private Long totalHired;

    @Column(name = "decline_referrals")
    private Long declineReferrals;

    @Column(name = "rejected")
    private Long rejected;

    @Column(name = "payout")
    private Long payout;

    @Column(name = "pending_payout")
    private Long pendingPayout;

    @Column(name = "role")
    private String role;

    @Column(name = "status")
    private String status;

    @Column(name = "possible_payout")
    private Long possiblePayout;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;
}
