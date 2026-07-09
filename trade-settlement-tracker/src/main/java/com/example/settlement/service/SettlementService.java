package com.example.settlement.service;

import com.example.settlement.entity.Settlement;
import com.example.settlement.entity.SettlementStatus;
import com.example.settlement.exception.ResourceNotFoundException;
import com.example.settlement.repository.SettlementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository settlementRepository;

    public SettlementService(SettlementRepository settlementRepository) {
        this.settlementRepository = settlementRepository;
    }

    @Transactional(readOnly = true)
    public List<Settlement> getAllSettlements() {
        return settlementRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Settlement getSettlement(Long id) {
        return settlementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Settlement> getByStatus(SettlementStatus status) {
        return settlementRepository.findByStatus(status);
    }

    /**
     * Marks a PENDING settlement as SETTLED, stamping the actual settlement date.
     */
    @Transactional
    public Settlement settle(Long id) {
        Settlement settlement = getSettlement(id);
        if (settlement.getStatus() != SettlementStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING settlements can be settled; current status is " + settlement.getStatus());
        }
        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setActualSettlementDate(Instant.now());
        settlement.setFailureReason(null);
        return settlementRepository.save(settlement);
    }

    /**
     * Marks a settlement as FAILED with a reason.
     */
    @Transactional
    public Settlement fail(Long id, String reason) {
        Settlement settlement = getSettlement(id);
        if (settlement.getStatus() == SettlementStatus.SETTLED) {
            throw new IllegalStateException("A SETTLED settlement cannot be marked FAILED");
        }
        settlement.setStatus(SettlementStatus.FAILED);
        settlement.setFailureReason(reason);
        return settlementRepository.save(settlement);
    }
}
