package com.example.purchaseconversionservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@AllArgsConstructor
@Getter
public class Purchase {
    private UUID id;
    private String description;
    private LocalDate transactionDate;
    private BigDecimal amountUsd;
}
