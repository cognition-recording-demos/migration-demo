package com.example.settlement.entity;

/**
 * Lifecycle of a settlement instruction.
 */
public enum SettlementStatus {
    PENDING,
    SETTLED,
    FAILED,
    CANCELLED
}
