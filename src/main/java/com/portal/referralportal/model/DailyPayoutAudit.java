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
@Table(name = "DailyPayoutAudit")
public class DailyPayoutAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date")
    private Date date;

    @Column(name = "candidate_id")
    private Long candidateId;

    @Column(name = "req_id")
    private String reqId;

    @Column(name = "amount_due")
    private String amountDue;

    @Column(name = "invoice_number")
    private String invoiceNumber;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;
}
