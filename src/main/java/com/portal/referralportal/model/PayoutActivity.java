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
@Table(name = "PayoutActivity")
public class PayoutActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fileLink")
    private String file;

    @Column(name = "date")
    private Date date;

    @Column(name = "recruiter_id")
    private Long recruiterId;

    @Column(name = "type")
    private String type;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;
}
