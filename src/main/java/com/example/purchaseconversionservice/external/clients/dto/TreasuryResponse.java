package com.example.purchaseconversionservice.external.clients.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record TreasuryResponse(
        List<TreasuryRate> data
) {}