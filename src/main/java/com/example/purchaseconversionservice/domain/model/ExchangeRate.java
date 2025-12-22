package com.example.purchaseconversionservice.domain.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record ExchangeRate(
        String currency,
        BigDecimal rate,
        LocalDate effectiveDate
) {}
