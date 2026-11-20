package com.auction.repository;

import com.auction.domain.Lot;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LotRepository extends JpaRepository<Lot, Long> {

    @EntityGraph(attributePaths = {"auction", "category"})
    Optional<Lot> findWithAuctionById(Long id);
}