package com.example.settlement.repository;

import com.example.settlement.entity.Settlement;
import com.example.settlement.entity.SettlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    List<Settlement> findByStatus(SettlementStatus status);

    Optional<Settlement> findByTradeId(Long tradeId);
}
