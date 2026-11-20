package com.auction.repository;

import com.auction.domain.Auction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    @EntityGraph(attributePaths = "seller")
    List<Auction> findAllByOrderByEndsAtAsc();

    @EntityGraph(attributePaths = {"seller", "lots", "lots.category"})
    Optional<Auction> findWithLotsById(Long id);
}