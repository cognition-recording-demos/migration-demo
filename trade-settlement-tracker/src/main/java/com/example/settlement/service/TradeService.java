package com.example.settlement.service;

import com.example.settlement.dto.TradeRequest;
import com.example.settlement.entity.Settlement;
import com.example.settlement.entity.SettlementStatus;
import com.example.settlement.entity.Trade;
import com.example.settlement.exception.ResourceNotFoundException;
import com.example.settlement.repository.SettlementRepository;
import com.example.settlement.repository.TradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TradeService {

    private final TradeRepository tradeRepository;
    private final SettlementRepository settlementRepository;

    public TradeService(TradeRepository tradeRepository,
                        SettlementRepository settlementRepository) {
        this.tradeRepository = tradeRepository;
        this.settlementRepository = settlementRepository;
    }

    @Transactional(readOnly = true)
    public List<Trade> getAllTrades() {
        return tradeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Trade getTrade(Long id) {
        return tradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + id));
    }

    /**
     * Books a trade and opens a matching PENDING settlement instruction.
     */
    @Transactional
    public Trade bookTrade(TradeRequest request) {
        Trade trade = new Trade();
        trade.setTradeReference(generateReference());
        trade.setCounterparty(request.getCounterparty());
        trade.setInstrument(request.getInstrument());
        trade.setDirection(request.getDirection());
        trade.setQuantity(request.getQuantity());
        trade.setPrice(request.getPrice());
        trade.setCurrency(request.getCurrency().toUpperCase());
        trade.setTradeDate(request.getTradeDate());
        trade.setSettlementDate(request.getSettlementDate());

        Trade saved = tradeRepository.save(trade);

        Settlement settlement = new Settlement();
        settlement.setTrade(saved);
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setExpectedSettlementDate(saved.getSettlementDate());
        settlementRepository.save(settlement);

        return saved;
    }

    private String generateReference() {
        long next = tradeRepository.count() + 1;
        return String.format("TRD-%06d", next);
    }
}
