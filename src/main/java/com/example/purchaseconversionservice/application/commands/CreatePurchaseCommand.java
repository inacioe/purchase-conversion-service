package com.example.purchaseconversionservice.application.ports.commands;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Builder
public record CreatePurchaseCommand(
        UUID purchaseId,
        String description,
        LocalDate transactionDate,
        BigDecimal amountUsd
) {}
