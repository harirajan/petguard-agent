package com.hari.petguardagent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "claim_reference", unique = true)
    private String claimReference;

    private String condition;

    @Column(name = "vet_bill_amount")
    private double vetBillAmount;

    @Column(name = "estimated_payout")
    private double estimatedPayout;

    private String status;

    @Column(name = "submitted_at")
    private String submittedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getClaimReference() { return claimReference; }
    public void setClaimReference(String claimReference) { this.claimReference = claimReference; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public double getVetBillAmount() { return vetBillAmount; }
    public void setVetBillAmount(double vetBillAmount) { this.vetBillAmount = vetBillAmount; }
    public double getEstimatedPayout() { return estimatedPayout; }
    public void setEstimatedPayout(double estimatedPayout) { this.estimatedPayout = estimatedPayout; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
}