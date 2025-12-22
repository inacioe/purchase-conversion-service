package com.example.purchaseconversionservice.application.ports.out;

import com.example.purchaseconversionservice.domain.model.ExchangeRate;

import java.time.LocalDate;
import java.util.Optional;

public interface ExchangeRateProvider {

    Optional<ExchangeRate> getRate(
            String currency,
            LocalDate purchaseDate,
            LocalDate notBefore
    );
}