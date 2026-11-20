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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "lot")
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "seller_notes", columnDefinition = "text")
    private String sellerNotes;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "starting_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal startingPrice;

    @Column(name = "min_increment", nullable = false, precision = 12, scale = 2)
    private BigDecimal minIncrement = new BigDecimal("1.00");

    @Column(name = "current_price", precision = 12, scale = 2)
    private BigDecimal currentPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private LotStatus status = LotStatus.PENDING_MODERATION;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leading_bid_id")
    private Bid leadingBid;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "lot")
    private List<Bid> bids = new ArrayList<>();

    protected Lot() {
        // for JPA
    }

    public Lot(Category category, String title, String sellerNotes, String description,
               BigDecimal startingPrice, BigDecimal minIncrement) {
        this.category = category;
        this.title = title;
        this.sellerNotes = sellerNotes;
        this.description = description;
        this.startingPrice = startingPrice;
        this.minIncrement = minIncrement;
    }

    public void updateDetails(Category category, String title, String sellerNotes, String description,
                              BigDecimal startingPrice, BigDecimal minIncrement) {
        this.category = category;
        this.title = title;
        this.sellerNotes = sellerNotes;
        this.description = description;
        this.startingPrice = startingPrice;
        this.minIncrement = minIncrement;
    }

    void setAuction(Auction auction) { this.auction = auction; }

    public Long getId() { return id; }
    public Auction getAuction() { return auction; }
    public Category getCategory() { return category; }
    public String getTitle() { return title; }
    public String getSellerNotes() { return sellerNotes; }
    public String getDescription() { return description; }
    public BigDecimal getStartingPrice() { return startingPrice; }
    public BigDecimal getMinIncrement() { return minIncrement; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public LotStatus getStatus() { return status; }
    public void setStatus(LotStatus status) { this.status = status; }
    public Bid getLeadingBid() { return leadingBid; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Bid> getBids() { return bids; }
}