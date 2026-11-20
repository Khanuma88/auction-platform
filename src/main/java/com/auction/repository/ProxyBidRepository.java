package com.auction.repository;

import com.auction.domain.ProxyBid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProxyBidRepository extends JpaRepository<ProxyBid, Long> {

    Optional<ProxyBid> findByLotIdAndBidderId(Long lotId, Long bidderId);

    List<ProxyBid> findByLotIdAndActiveTrue(Long lotId);
}