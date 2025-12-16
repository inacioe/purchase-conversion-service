package com.example.purchaseconversionservice.application.ports.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePurchaseCommand(
        String description,
        LocalDate transactionDate,
        BigDecimal amountUsd
) {}
