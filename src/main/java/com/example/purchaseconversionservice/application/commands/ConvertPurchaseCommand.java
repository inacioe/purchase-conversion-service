package com.example.purchaseconversionservice.application.commands;

import lombok.Builder;

@Builder
public record ConvertPurchaseCommand(
        String purchaseId,
        String targetCurrency
) {}
