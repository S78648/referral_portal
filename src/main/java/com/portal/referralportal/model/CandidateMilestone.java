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
@Table(name = "candidatemilestone")
public class CandidateMilestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MANY milestones entries belong to ONE candidate
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", referencedColumnName = "id", nullable = false)
    private Candidate candidate;

    // MANY candidate entries belong to ONE milestone
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "milestone_id", referencedColumnName = "id", nullable = false)
    private Milestone milestone;

    @Column(name = "status")
    private String status; // Pending, Completed, Paid

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "passed_date")
    private Date passedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "payout_date")
    private Date payoutDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_date")
    private Date createdDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_date")
    private Date updatedDate;
}
