package com.github.aliosmarchehade.leilao.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.github.aliosmarchehade.leilao.model.Bid;

public interface BidRepository extends JpaRepository<Bid, Long> {

    Page<Bid> findByLeilaoIdOrderByValueBidDesc(
        Long leilaoId,
        Pageable pageable
    );
}