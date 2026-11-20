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
@Table(name = "bid")
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bidder_id", nullable = false)
    private AppUser bidder;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BidKind kind = BidKind.MANUAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BidStatus status = BidStatus.ACCEPTED;

    @Column(name = "placed_at", nullable = false)
    private Instant placedAt = Instant.now();

    protected Bid() {
        // for JPA
    }

    public Bid(Lot lot, AppUser bidder, BigDecimal amount, BidKind kind) {
        this.lot = lot;
        this.bidder = bidder;
        this.amount = amount;
        this.kind = kind;
    }

    public Long getId() { return id; }
    public Lot getLot() { return lot; }
    public AppUser getBidder() { return bidder; }
    public BigDecimal getAmount() { return amount; }
    public BidKind getKind() { return kind; }
    public BidStatus getStatus() { return status; }
    public void setStatus(BidStatus status) { this.status = status; }
    public Instant getPlacedAt() { return placedAt; }
}