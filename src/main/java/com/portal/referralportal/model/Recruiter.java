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
@Table(name = "Recruiter")
public class Recruiter {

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

    @Column(name = "status")
    private String status;

    @Column(name = "role")
    private String role;

    @Temporal(TemporalType.DATE)
    @Column(name = "date_signedUp")
    private Date dateSignedUp;

    @Temporal(TemporalType.DATE)
    @Column(name = "last_login")
    private Date lastLogin;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;
}
