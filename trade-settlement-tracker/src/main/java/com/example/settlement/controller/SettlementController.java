package com.example.settlement.controller;

import com.example.settlement.entity.Settlement;
import com.example.settlement.entity.SettlementStatus;
import com.example.settlement.service.SettlementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @GetMapping
    public List<Settlement> getAll() {
        return settlementService.getAllSettlements();
    }

    @GetMapping("/{id}")
    public Settlement getOne(@PathVariable Long id) {
        return settlementService.getSettlement(id);
    }

    @GetMapping("/status/{status}")
    public List<Settlement> getByStatus(@PathVariable SettlementStatus status) {
        return settlementService.getByStatus(status);
    }

    @PostMapping("/{id}/settle")
    public Settlement settle(@PathVariable Long id) {
        return settlementService.settle(id);
    }

    @PostMapping("/{id}/fail")
    public Settlement fail(@PathVariable Long id,
                           @RequestParam(name = "reason", defaultValue = "Unspecified") String reason) {
        return settlementService.fail(id, reason);
    }
}
