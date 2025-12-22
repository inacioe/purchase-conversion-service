package com.example.purchaseconversionservice.external.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record TreasuryRate(
        @JsonProperty("currency")
        String currency,

        @JsonProperty("exchange_rate")
        BigDecimal exchangeRate,

        @JsonProperty("effective_date")
        LocalDate effectiveDate
) {}
