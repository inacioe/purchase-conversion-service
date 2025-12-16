package com.example.purchaseconversionservice.domain.model;

import jakarta.validation.constraints.*;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
public class Purchase {
    private UUID id;
    private String description;
    private LocalDate transactionDate;
    private BigDecimal amountUsd;
}
