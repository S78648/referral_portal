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
@Table(name = "RecruiterActivity")
public class RecruiterActivity {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "recruiter_id")
    private Long recruiterId;

    @Column(name = "activity")
    private String activity;

    @Column(name = "date")
    private Date date;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;

}
