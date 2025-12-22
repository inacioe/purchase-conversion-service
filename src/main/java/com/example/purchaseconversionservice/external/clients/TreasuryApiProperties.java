package com.example.purchaseconversionservice.external.clients;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "treasury")
@Getter
@Setter
public class TreasuryApiProperties {

    private String baseUrl;
    private Endpoints endpoints;

    @Getter
    @Setter
    public static class Endpoints {
        private String ratesOfExchange;
    }
}

