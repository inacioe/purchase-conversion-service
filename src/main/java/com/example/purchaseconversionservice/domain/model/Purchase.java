package com.example.purchaseconversionservice.domain.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record Purchase(
        String id,
        String description,
        LocalDate transactionDate,
        BigDecimal amountUsd
) {}
