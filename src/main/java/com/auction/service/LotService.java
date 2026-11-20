package com.auction.service;

import com.auction.domain.Auction;
import com.auction.domain.Category;
import com.auction.domain.Lot;
import com.auction.repository.AuctionRepository;
import com.auction.repository.CategoryRepository;
import com.auction.repository.LotRepository;
import com.auction.web.form.LotForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LotService {

    private final LotRepository lots;
    private final AuctionRepository auctions;
    private final CategoryRepository categories;

    public LotService(LotRepository lots, AuctionRepository auctions, CategoryRepository categories) {
        this.lots = lots;
        this.auctions = auctions;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<Category> allCategories() {
        return categories.findAllByOrderByNameAsc();
    }

    @Transactional
    public Lot create(Long auctionId, LotForm form) {
        Auction auction = auctions.findById(auctionId).orElseThrow(() -> new NotFoundException("Auction", auctionId));
        Lot lot = new Lot(category(form.getCategoryId()), form.getTitle().trim(), form.getSellerNotes(),
                form.getDescription(), form.getStartingPrice(), form.getMinIncrement());
        auction.addLot(lot);
        return lots.save(lot);
    }

    @Transactional
    public Long update(Long lotId, LotForm form) {
        Lot lot = lots.findWithAuctionById(lotId).orElseThrow(() -> new NotFoundException("Lot", lotId));
        lot.updateDetails(category(form.getCategoryId()), form.getTitle().trim(), form.getSellerNotes(),
                form.getDescription(), form.getStartingPrice(), form.getMinIncrement());
        return lot.getAuction().getId();
    }

    @Transactional
    public Long delete(Long lotId) {
        Lot lot = lots.findWithAuctionById(lotId).orElseThrow(() -> new NotFoundException("Lot", lotId));
        Auction auction = lot.getAuction();
        auction.removeLot(lot);
        return auction.getId();
    }

    @Transactional(readOnly = true)
    public Lot getWithAuction(Long lotId) {
        return lots.findWithAuctionById(lotId).orElseThrow(() -> new NotFoundException("Lot", lotId));
    }

    @Transactional(readOnly = true)
    public LotForm formFor(Long lotId) {
        Lot lot = getWithAuction(lotId);
        LotForm form = new LotForm();
        form.setTitle(lot.getTitle());
        form.setCategoryId(lot.getCategory().getId());
        form.setSellerNotes(lot.getSellerNotes());
        form.setDescription(lot.getDescription());
        form.setStartingPrice(lot.getStartingPrice());
        form.setMinIncrement(lot.getMinIncrement());
        return form;
    }

    private Category category(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
    }
}