package com.portal.referralportal.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "transaction") // ⚠️ avoid lazy-load recursion
@Entity
@Table(name = "TransactionHistory")
public class TransactionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * MANY history rows → ONE transaction
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "transaction_id",
            referencedColumnName = "id",
            nullable = false
    )
    private Transactions transaction;

    // kept for reporting / denormalization (✔ good choice)
    @Column(name = "req_id", nullable = false)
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

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_date", updatable = false)
    private Date createdDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_date")
    private Date updatedDate;
}

