package com.example.purchaseconversionservice.external.clients;

import com.example.purchaseconversionservice.application.exceptions.UnsupportedCurrencyException;
import com.example.purchaseconversionservice.application.ports.out.ExchangeRateProvider;
import com.example.purchaseconversionservice.domain.model.ExchangeRate;
import com.example.purchaseconversionservice.external.clients.dto.TreasuryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Component
public class TreasuryClient implements ExchangeRateProvider {

    private final RestTemplate restTemplate;
    private final TreasuryApiProperties properties;

    public TreasuryClient(
            RestTemplate restTemplate,
            TreasuryApiProperties properties
    ) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    @Override
    public Optional<ExchangeRate> getRate(String currency, LocalDate purchaseDate, LocalDate notBefore) {
        String treasuryCurrency =
                TreasuryCurrencyMapping.resolve(currency)
                        .orElseThrow(() ->
                                new UnsupportedCurrencyException(currency)
                        );

        TreasuryResponse response = fetchTreasuryRates(treasuryCurrency, notBefore, purchaseDate);

        if (response.data().isEmpty()) {
            log.warn(
                    "No exchange rate found for currency={} between {} and {}",
                    currency, notBefore, purchaseDate
            );
            return Optional.empty();
        }

        return response.data().stream()
                .findFirst()
                .map(rate ->
                        new ExchangeRate(
                                currency,
                                rate.exchangeRate(),
                                rate.effectiveDate()
                        )
                );
    }

    private TreasuryResponse fetchTreasuryRates(String treasuryCurrency, LocalDate from, LocalDate to) {
        log.debug(
                "Fetching exchange rate for currency={} from={} to={}",
                treasuryCurrency, from, to
        );

        String url = UriComponentsBuilder
                .fromHttpUrl(properties.getBaseUrl())
                .path(properties.getEndpoints().getRatesOfExchange())
                .queryParam("fields", "currency,exchange_rate,effective_date")
                .queryParam(
                        "filter",
                        String.format(
                                "country_currency_desc:eq:%s,effective_date:gte:%s,effective_date:lte:%s",
                                treasuryCurrency,
                                from,
                                to
                        )
                )
                .queryParam("sort", "-effective_date")
                .queryParam("page[size]", 1)
                .queryParam("format", "json")
                .toUriString();

        return restTemplate.getForObject(url, TreasuryResponse.class);
    }
}
