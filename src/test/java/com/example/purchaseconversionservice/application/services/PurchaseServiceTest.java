package com.example.purchaseconversionservice.application.services;

import com.example.purchaseconversionservice.application.commands.ConvertPurchaseCommand;
import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;
import com.example.purchaseconversionservice.application.exceptions.NoValidRateFoundException;
import com.example.purchaseconversionservice.application.exceptions.PurchaseNotFoundException;
import com.example.purchaseconversionservice.application.ports.out.ExchangeRateProvider;
import com.example.purchaseconversionservice.application.ports.out.PurchaseRepositoryPort;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseAmountException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseDateException;
import com.example.purchaseconversionservice.domain.model.ExchangeRate;
import com.example.purchaseconversionservice.domain.model.Purchase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PurchaseServiceTest {
    @Mock
    private PurchaseRepositoryPort repository;
    @Mock
    private ExchangeRateProvider exchangeRateProvider;

    @InjectMocks
    private PurchaseService service;

    @Test
    void createsPurchaseSuccessfully() {
        String id = String.valueOf(UUID.randomUUID());

        CreatePurchaseCommand command = CreatePurchaseCommand.builder()
                .purchaseId(id)
                .description("Coffee")
                .transactionDate(LocalDate.now().minusDays(1))
                .amountUsd(new BigDecimal("10.50"))
                .build();

        service.create(command);

        verify(repository).save(argThat(purchase ->
                purchase.id().equals(command.purchaseId()) &&
                        purchase.description().equals(command.description()) &&
                        purchase.transactionDate().equals(command.transactionDate()) &&
                        purchase.amountUsd().equals(command.amountUsd())
        ));
    }

    @Test
    void convertsPurchaseSuccessfully() {
        Purchase purchase = Purchase.builder().id(String.valueOf(UUID.randomUUID()))
                .description("testing purchase")
                .amountUsd(BigDecimal.valueOf(25.0))
                .transactionDate(LocalDate.now()).build();
        ExchangeRate exchangeRate = ExchangeRate.builder()
                .effectiveDate(LocalDate.now())
                .rate(BigDecimal.valueOf(0.7444))
                .currency("GBP").build();

        when(repository.findById(String.valueOf(purchase.id()))).thenReturn(Optional.of(purchase));
        when(exchangeRateProvider.getRate("GBP",
                purchase.transactionDate(), purchase.transactionDate().minusMonths(6)))
                .thenReturn(Optional.of(exchangeRate));

        BigDecimal expectedConvertedAmount = BigDecimal.valueOf(18.61);
        ConvertPurchaseCommand command = ConvertPurchaseCommand.builder()
                .purchaseId(String.valueOf(purchase.id()))
                .targetCurrency("GBP")
                .build();
        ConvertedPurchaseResponse response = service.convert(command);

        assertEquals(exchangeRate.rate(), response.exchangeRate());
        assertEquals(expectedConvertedAmount, response.convertedAmount());
    }

    @Test
    void throwsPurchaseNotFoundExceptionWhenPurchaseDoesNotExist() {
        String purchaseId = String.valueOf(UUID.randomUUID());
        ConvertPurchaseCommand command = ConvertPurchaseCommand.builder()
                .purchaseId(purchaseId)
                .targetCurrency("GBP")
                .build();

        when(repository.findById(purchaseId))
                .thenReturn(Optional.empty());

        assertThrows(
                PurchaseNotFoundException.class,
                () -> service.convert(command)
        );

        verify(repository).findById(purchaseId);
        verifyNoInteractions(exchangeRateProvider);
    }

    @Test
    void throwsExceptionWhenTransactionDateIsInFuture() {
        CreatePurchaseCommand command = CreatePurchaseCommand.builder()
                .purchaseId(String.valueOf(UUID.randomUUID()))
                .description("Coffee")
                .transactionDate(LocalDate.now().plusDays(1))
                .amountUsd(new BigDecimal("10.50"))
                .build();

        assertThrows(
                InvalidPurchaseDateException.class,
                () -> service.create(command)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void throwsExceptionWhenAmountIsZero() {
        CreatePurchaseCommand command = CreatePurchaseCommand.builder()
                .purchaseId(String.valueOf(UUID.randomUUID()))
                .description("Coffee")
                .transactionDate(LocalDate.now())
                .amountUsd(BigDecimal.ZERO)
                .build();

        assertThrows(
                InvalidPurchaseAmountException.class,
                () -> service.create(command)
        );

        Currency currency = Currency.getInstance("GBP");
        System.out.println("Currency Symbol: " + currency.getDisplayName());

        verify(repository, never()).save(any());
    }

    @Test
    void throwsNoValidRateFoundExceptionWhenNoExchangeRateIsFound() {
        String purchaseId = String.valueOf(UUID.randomUUID());

        Purchase purchase = new Purchase(
                purchaseId,
                "Coffee",
                LocalDate.of(2025, 1, 15),
                new BigDecimal("64.25")
        );

        ConvertPurchaseCommand command = new ConvertPurchaseCommand(
                purchaseId,
                "GBP"
        );

        when(repository.findById(purchaseId))
                .thenReturn(Optional.of(purchase));

        when(exchangeRateProvider.getRate(
                eq("GBP"),
                eq(purchase.transactionDate()
                ), eq(purchase.transactionDate().minusMonths(6))))
                .thenReturn(Optional.empty());

        assertThrows(
                NoValidRateFoundException.class,
                () -> service.convert(command)
        );

        verify(repository).findById(purchaseId);
        verify(exchangeRateProvider)
                .getRate("GBP", purchase.transactionDate(), purchase.transactionDate().minusMonths(6));
    }
}
