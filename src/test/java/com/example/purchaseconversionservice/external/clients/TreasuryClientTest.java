package com.example.purchaseconversionservice.external.clients;

import com.example.purchaseconversionservice.domain.model.ExchangeRate;
import com.example.purchaseconversionservice.external.clients.dto.TreasuryRate;
import com.example.purchaseconversionservice.external.clients.dto.TreasuryResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(SpringExtension.class)
class TreasuryClientTest {

    private RestTemplate restTemplate;
    private MockRestServiceServer mockServer;
    private TreasuryClient client;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        TreasuryApiProperties properties = new TreasuryApiProperties();
        properties.setBaseUrl("https://api.test/");
        properties.setEndpoints(new TreasuryApiProperties.Endpoints());
        properties.getEndpoints().setRatesOfExchange("rates");

        client = new TreasuryClient(restTemplate, properties);
    }

    @Test
    void returnsExchangeRateWhenRateExists() throws JsonProcessingException {
        LocalDate purchaseDate = LocalDate.now();
        LocalDate notBefore = LocalDate.now().minusMonths(6);
        LocalDate effectiveDate = purchaseDate.minusDays(7);

        TreasuryResponse response = TreasuryResponse.builder()
                .data(List.of(TreasuryRate.builder()
                        .currency("Euro")
                        .exchangeRate(BigDecimal.valueOf(0.92))
                        .effectiveDate(effectiveDate)
                        .build()))
                .build();

        mockServer.expect(requestTo(containsString("country_currency_desc:eq:Euro")))
                .andRespond(
                        withSuccess(objectMapper.writeValueAsString(response), MediaType.APPLICATION_JSON)
                );


        Optional<ExchangeRate> result =
                client.getRate("EUR", purchaseDate, notBefore);

        assertTrue(result.isPresent());

        ExchangeRate rate = result.get();
        assertEquals("EUR", rate.currency());
        assertEquals(new BigDecimal("0.92"), rate.rate());
        assertEquals(effectiveDate, rate.effectiveDate());

        mockServer.verify();
    }

    @Test
    void returnsEmptyWhenNoRateFound() throws JsonProcessingException {
        LocalDate purchaseDate = LocalDate.now();
        LocalDate notBefore = LocalDate.now().minusMonths(6);

        TreasuryResponse response = TreasuryResponse.builder()
                .data(List.of())
                .build();

        mockServer.expect(anything())
                .andRespond(withSuccess(objectMapper.writeValueAsString(response), MediaType.APPLICATION_JSON));

        Optional<ExchangeRate> result =
                client.getRate("EUR", purchaseDate, notBefore);

        assertTrue(result.isEmpty());

        mockServer.verify();
    }
}
