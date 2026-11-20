package com.auction.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;


@Entity
@Table(name = "moderation_case")
public class ModerationCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @Column(name = "flag_reason", nullable = false, length = 500)
    private String flagReason;

    @Column(name = "ai_suggested_category", length = 100)
    private String aiSuggestedCategory;

    @Column(name = "ai_confidence", precision = 4, scale = 3)
    private BigDecimal aiConfidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ModerationStatus status = ModerationStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private AppUser reviewer;

    @Column(name = "decision_note", length = 500)
    private String decisionNote;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "decided_at")
    private Instant decidedAt;

    protected ModerationCase() {
        // for JPA
    }

    public ModerationCase(Lot lot, String flagReason, String aiSuggestedCategory, BigDecimal aiConfidence) {
        this.lot = lot;
        this.flagReason = flagReason;
        this.aiSuggestedCategory = aiSuggestedCategory;
        this.aiConfidence = aiConfidence;
    }

    public void decide(AppUser reviewer, ModerationStatus decision, String note) {
        this.reviewer = reviewer;
        this.status = decision;
        this.decisionNote = note;
        this.decidedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Lot getLot() { return lot; }
    public String getFlagReason() { return flagReason; }
    public String getAiSuggestedCategory() { return aiSuggestedCategory; }
    public BigDecimal getAiConfidence() { return aiConfidence; }
    public ModerationStatus getStatus() { return status; }
    public AppUser getReviewer() { return reviewer; }
    public String getDecisionNote() { return decisionNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDecidedAt() { return decidedAt; }
}