package com.auction.repository;

import com.auction.domain.ModerationCase;
import com.auction.domain.ModerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModerationCaseRepository extends JpaRepository<ModerationCase, Long> {

    List<ModerationCase> findByStatusOrderByCreatedAtAsc(ModerationStatus status);
}