package com.portal.referralportal.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;  // employee_id , recruiter_id

    private String name;
    private String email;
    private String country;
    private String role;       // employee, recruiter, admin
    private String status;

    @Column(name = "provider")
    private String provider;   // sso - outlook,google

    @Column(name = "last_login")
    private Date lastLogin;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;

    // optional: extra fields for security, etc.
}

