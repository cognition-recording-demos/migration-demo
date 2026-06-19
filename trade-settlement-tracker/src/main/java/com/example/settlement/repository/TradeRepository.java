package com.example.settlement.repository;

import com.example.settlement.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {

    Optional<Trade> findByTradeReference(String tradeReference);

    boolean existsByTradeReference(String tradeReference);
}
