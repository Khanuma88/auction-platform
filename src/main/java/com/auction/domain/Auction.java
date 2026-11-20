package com.auction.domain;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "auction")
public class Auction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private AppUser seller;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuctionStatus status = AuctionStatus.DRAFT;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Column(name = "original_ends_at", nullable = false)
    private Instant originalEndsAt;

    @Column(name = "anti_snipe_window_sec", nullable = false)
    private int antiSnipeWindowSec = 120;

    @Column(name = "extension_sec", nullable = false)
    private int extensionSec = 120;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "auction", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Lot> lots = new ArrayList<>();

    protected Auction() {
        // for JPA
    }

    public Auction(AppUser seller, String title, String description, Instant startsAt, Instant endsAt) {
        this.seller = seller;
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.originalEndsAt = endsAt;
    }

    public void updateDetails(String title, String description, Instant startsAt, Instant endsAt,
                              int antiSnipeWindowSec, int extensionSec) {
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.originalEndsAt = endsAt;
        this.antiSnipeWindowSec = antiSnipeWindowSec;
        this.extensionSec = extensionSec;
    }

    public void configureAntiSniping(int antiSnipeWindowSec, int extensionSec) {
        this.antiSnipeWindowSec = antiSnipeWindowSec;
        this.extensionSec = extensionSec;
    }

    public void addLot(Lot lot) {
        lots.add(lot);
        lot.setAuction(this);
    }

    public void removeLot(Lot lot) {
        lots.remove(lot);
        lot.setAuction(null);
    }

    public Long getId() { return id; }
    public AppUser getSeller() { return seller; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public AuctionStatus getStatus() { return status; }
    public void setStatus(AuctionStatus status) { this.status = status; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public Instant getOriginalEndsAt() { return originalEndsAt; }
    public int getAntiSnipeWindowSec() { return antiSnipeWindowSec; }
    public int getExtensionSec() { return extensionSec; }
    public Instant getClosedAt() { return closedAt; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Lot> getLots() { return lots; }
}