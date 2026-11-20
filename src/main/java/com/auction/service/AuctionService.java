package com.auction.service;

import com.auction.domain.AppUser;
import com.auction.domain.Auction;
import com.auction.repository.AppUserRepository;
import com.auction.repository.AuctionRepository;
import com.auction.web.form.AuctionForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class AuctionService {

    static final String DEMO_SELLER = "seller1";

    private final AuctionRepository auctions;
    private final AppUserRepository users;
    private final ZoneId zone = ZoneId.systemDefault();

    public AuctionService(AuctionRepository auctions, AppUserRepository users) {
        this.auctions = auctions;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<Auction> findAll() {
        return auctions.findAllByOrderByEndsAtAsc();
    }

    @Transactional(readOnly = true)
    public Auction getWithLots(Long id) {
        return auctions.findWithLotsById(id).orElseThrow(() -> new NotFoundException("Auction", id));
    }

    @Transactional
    public Auction create(AuctionForm form) {
        AppUser seller = users.findByUsername(DEMO_SELLER)
                .orElseThrow(() -> new IllegalStateException("Demo seller missing; check V3 seed data"));
        Auction auction = new Auction(seller, form.getTitle().trim(), form.getDescription(),
                toInstant(form.getStartsAt()), toInstant(form.getEndsAt()));
        auction.configureAntiSniping(form.getAntiSnipeWindowSec(), form.getExtensionSec());
        return auctions.save(auction);
    }

    @Transactional
    public void update(Long id, AuctionForm form) {
        Auction auction = auctions.findById(id).orElseThrow(() -> new NotFoundException("Auction", id));
        auction.updateDetails(form.getTitle().trim(), form.getDescription(),
                toInstant(form.getStartsAt()), toInstant(form.getEndsAt()),
                form.getAntiSnipeWindowSec(), form.getExtensionSec());
    }

    @Transactional
    public void delete(Long id) {
        Auction auction = auctions.findById(id).orElseThrow(() -> new NotFoundException("Auction", id));
        auctions.delete(auction);
    }

    @Transactional(readOnly = true)
    public AuctionForm formFor(Long id) {
        Auction auction = auctions.findById(id).orElseThrow(() -> new NotFoundException("Auction", id));
        AuctionForm form = new AuctionForm();
        form.setTitle(auction.getTitle());
        form.setDescription(auction.getDescription());
        form.setStartsAt(LocalDateTime.ofInstant(auction.getStartsAt(), zone));
        form.setEndsAt(LocalDateTime.ofInstant(auction.getEndsAt(), zone));
        form.setAntiSnipeWindowSec(auction.getAntiSnipeWindowSec());
        form.setExtensionSec(auction.getExtensionSec());
        return form;
    }

    public boolean endsAfterStart(AuctionForm form) {
        return form.getStartsAt() == null || form.getEndsAt() == null
                || form.getEndsAt().isAfter(form.getStartsAt());
    }

    private Instant toInstant(LocalDateTime value) {
        return value.atZone(zone).toInstant();
    }
}