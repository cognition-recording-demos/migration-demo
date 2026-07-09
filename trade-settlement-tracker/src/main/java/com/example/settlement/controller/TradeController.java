package com.example.settlement.controller;

import com.example.settlement.dto.TradeRequest;
import com.example.settlement.entity.Trade;
import com.example.settlement.service.TradeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping
    public List<Trade> getAll() {
        return tradeService.getAllTrades();
    }

    @GetMapping("/{id}")
    public Trade getOne(@PathVariable Long id) {
        return tradeService.getTrade(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Trade book(@Valid @RequestBody TradeRequest request) {
        return tradeService.bookTrade(request);
    }
}
