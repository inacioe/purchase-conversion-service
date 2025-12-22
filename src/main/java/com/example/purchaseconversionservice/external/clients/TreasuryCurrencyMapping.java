package com.example.purchaseconversionservice.external.clients;

import java.util.Map;
import java.util.Optional;

public final class TreasuryCurrencyMapping {

    private static final Map<String, String> ISO_TO_COUNTRY_CURRENCY_DESC_TREASURY = Map.of(
            "BRL", "Brazil-Real",
            "EUR", "Euro Zone-Euro",
            "JPY", "Japan-Yen",
            "GBP", "United Kingdom-Pound"
    );

    private TreasuryCurrencyMapping() {}

    public static Optional<String> resolve(String isoCode) {
        return Optional.ofNullable(ISO_TO_COUNTRY_CURRENCY_DESC_TREASURY.get(isoCode));
    }
}