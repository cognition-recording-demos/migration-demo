package com.example.settlement;

import com.example.settlement.dto.TradeRequest;
import com.example.settlement.entity.Direction;
import com.example.settlement.entity.Settlement;
import com.example.settlement.entity.SettlementStatus;
import com.example.settlement.entity.Trade;
import com.example.settlement.repository.SettlementRepository;
import com.example.settlement.service.SettlementService;
import com.example.settlement.service.TradeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SettlementServiceTest {

    @Autowired
    private TradeService tradeService;

    @Autowired
    private SettlementService settlementService;

    @Autowired
    private SettlementRepository settlementRepository;

    @Test
    void bookingTradeOpensPendingSettlement() {
        Trade trade = tradeService.bookTrade(sampleRequest());

        Settlement settlement = settlementRepository.findByTradeId(trade.getId())
                .orElseThrow(() -> new AssertionError("settlement was not created"));

        assertEquals(SettlementStatus.PENDING, settlement.getStatus());
        assertNotNull(settlement.getExpectedSettlementDate());
    }

    @Test
    void settleMovesSettlementToSettled() {
        Trade trade = tradeService.bookTrade(sampleRequest());
        Settlement pending = settlementRepository.findByTradeId(trade.getId()).orElseThrow();

        Settlement settled = settlementService.settle(pending.getId());

        assertEquals(SettlementStatus.SETTLED, settled.getStatus());
        assertNotNull(settled.getActualSettlementDate());
    }

    @Test
    void settleTwiceIsRejected() {
        Trade trade = tradeService.bookTrade(sampleRequest());
        Settlement pending = settlementRepository.findByTradeId(trade.getId()).orElseThrow();
        settlementService.settle(pending.getId());

        assertThrows(IllegalStateException.class,
                () -> settlementService.settle(pending.getId()));
    }

    @Test
    void failRecordsReason() {
        Trade trade = tradeService.bookTrade(sampleRequest());
        Settlement pending = settlementRepository.findByTradeId(trade.getId()).orElseThrow();

        Settlement failed = settlementService.fail(pending.getId(), "Insufficient securities");

        assertEquals(SettlementStatus.FAILED, failed.getStatus());
        assertEquals("Insufficient securities", failed.getFailureReason());
    }

    private static TradeRequest sampleRequest() {
        Date today = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, 2);

        TradeRequest request = new TradeRequest();
        request.setCounterparty("ACME Securities");
        request.setInstrument("AAPL");
        request.setDirection(Direction.BUY);
        request.setQuantity(new BigDecimal("1000"));
        request.setPrice(new BigDecimal("187.45"));
        request.setCurrency("USD");
        request.setTradeDate(today);
        request.setSettlementDate(cal.getTime());
        return request;
    }
}
