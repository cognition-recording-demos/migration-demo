package com.example.settlement;

import com.example.settlement.dto.TradeRequest;
import com.example.settlement.entity.Direction;
import com.example.settlement.service.TradeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

/**
 * Seeds a couple of trades on startup so the API is non-empty in a fresh run.
 * Excluded under the "test" profile so it does not interfere with assertions.
 *
 * NOTE (legacy idiom intentional): date arithmetic via java.util.Calendar / java.util.Date.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final TradeService tradeService;

    public DataInitializer(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @Override
    public void run(String... args) {
        Date today = new Date();

        TradeRequest equity = new TradeRequest();
        equity.setCounterparty("ACME Securities");
        equity.setInstrument("AAPL");
        equity.setDirection(Direction.BUY);
        equity.setQuantity(new BigDecimal("1000"));
        equity.setPrice(new BigDecimal("187.45"));
        equity.setCurrency("USD");
        equity.setTradeDate(today);
        equity.setSettlementDate(plusDays(today, 2));
        tradeService.bookTrade(equity);

        TradeRequest bond = new TradeRequest();
        bond.setCounterparty("Global Custody Bank");
        bond.setInstrument("US912828YK06");
        bond.setDirection(Direction.SELL);
        bond.setQuantity(new BigDecimal("500000"));
        bond.setPrice(new BigDecimal("98.72"));
        bond.setCurrency("USD");
        bond.setTradeDate(today);
        bond.setSettlementDate(plusDays(today, 1));
        tradeService.bookTrade(bond);
    }

    private static Date plusDays(Date base, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(base);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return cal.getTime();
    }
}
