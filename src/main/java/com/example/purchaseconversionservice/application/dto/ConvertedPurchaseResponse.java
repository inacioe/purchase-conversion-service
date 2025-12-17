package com.example.purchaseconversionservice.application.dtos;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Builder
public record ConvertedPurchaseResponse(
        UUID id,
        String description,
        LocalDate transactionDate,
        BigDecimal originalAmountUsd,
        BigDecimal exchangeRate,
        BigDecimal convertedAmount
) {}
