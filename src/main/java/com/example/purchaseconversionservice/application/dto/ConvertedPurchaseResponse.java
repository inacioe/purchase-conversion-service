package com.example.purchaseconversionservice.application.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record ConvertedPurchaseResponse(
        String id,
        String description,
        LocalDate transactionDate,
        BigDecimal originalAmountUsd,
        BigDecimal exchangeRate,
        BigDecimal convertedAmount
) {}
