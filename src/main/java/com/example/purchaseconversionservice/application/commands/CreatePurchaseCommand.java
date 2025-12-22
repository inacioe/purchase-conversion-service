package com.example.purchaseconversionservice.application.commands;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record CreatePurchaseCommand(
        String purchaseId,
        String description,
        LocalDate transactionDate,
        BigDecimal amountUsd
) {}
