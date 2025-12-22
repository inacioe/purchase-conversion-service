package com.example.purchaseconversionservice.external.controllers;

import com.example.purchaseconversionservice.application.commands.ConvertPurchaseCommand;
import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;
import com.example.purchaseconversionservice.application.ports.in.PurchasePort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PurchaseController.class)
class PurchaseControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private PurchasePort purchasePort;

    @Test
    void createsPurchaseAndReturnId() throws Exception {
        String requestBody = """
        {
          "description": "Coffee break",
          "transactionDate": "2025-12-10",
          "amountUsd": 100.50
        }
        """;

        mockMvc.perform(post("/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().string(not(emptyString())));

        verify(purchasePort).create(any(CreatePurchaseCommand.class));
    }

    @Test
    void convertsPurchaseAndReturnConvertedPurchase() throws Exception {
        String purchaseId = String.valueOf(UUID.randomUUID());
        String targetCurrency = "BRL";
        ConvertPurchaseCommand convertPurchaseCommand = ConvertPurchaseCommand.builder()
                .purchaseId(purchaseId)
                .targetCurrency(targetCurrency)
                .build();
        ConvertedPurchaseResponse response =
                new ConvertedPurchaseResponse(
                        purchaseId,
                        "Coffee break",
                        LocalDate.of(2025, 12, 10),
                        new BigDecimal("10.00"),
                        new BigDecimal("4.00"),
                        new BigDecimal("40.00")
                );

        when(purchasePort.convert(convertPurchaseCommand))
                .thenReturn(response);
        String expectedJson = objectMapper.writeValueAsString(response);

        mockMvc.perform(post("/purchases/{id}/convert", purchaseId)
                        .param("targetCurrency", targetCurrency)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));

        verify(purchasePort).convert(convertPurchaseCommand);
    }

    @Test
    void returns400WhenPurchaseRequestIsInvalid() throws Exception {
        String requestBody = """
        {
          "description": " ",
          "transactionDate": "2025-01-15",
          "amountUsd": 10.5044
        }
        """;

        mockMvc.perform(post("/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(purchasePort);
    }
}