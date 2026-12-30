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
@Table(name = "Transactions")
public class Transactions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "candidate_id", referencedColumnName = "id")
    private Candidate candidate;

    @Column(name = "req_id")
    private String reqId;

    @Column(name = "candidate_stage")
    private String candidateStage;

    @Column(name = "current_milestone")
    private String currentMilestone;

    @Column(name = "total_amount")
    private String totalAmount;

    @Column(name = "paid_amount")
    private String paidAmount;

    @Column(name = "due_amount")
    private String dueAmount;

    @Temporal(TemporalType.DATE)
    @Column(name = "last_transaction_date")
    private Date lastTransactionDate;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;
}
