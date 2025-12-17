package com.example.purchaseconversionservice.application.commands;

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
