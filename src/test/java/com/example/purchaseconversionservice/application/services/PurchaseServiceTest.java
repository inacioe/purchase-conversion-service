package com.example.purchaseconversionservice.application.services;

import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.ports.out.PurchaseRepositoryPort;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseAmountException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseDateException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

    @Mock
    private PurchaseRepositoryPort repository;

    @InjectMocks
    private PurchaseService service;

    @Test
    void createsPurchaseSuccessfully() {
        UUID id = UUID.randomUUID();

        CreatePurchaseCommand command = CreatePurchaseCommand.builder()
                .purchaseId(id)
                .description("Coffee")
                .transactionDate(LocalDate.now().minusDays(1))
                .amountUsd(new BigDecimal("10.50"))
                .build();

        service.create(command);

        verify(repository).save(argThat(purchase ->
                purchase.getId().equals(command.purchaseId()) &&
                        purchase.getDescription().equals(command.description()) &&
                        purchase.getTransactionDate().equals(command.transactionDate()) &&
                        purchase.getAmountUsd().equals(command.amountUsd())
        ));
    }

    @Test
    void throwsExceptionWhenTransactionDateIsInFuture() {
        CreatePurchaseCommand command = CreatePurchaseCommand.builder()
                .purchaseId(UUID.randomUUID())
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
                .purchaseId(UUID.randomUUID())
                .description("Coffee")
                .transactionDate(LocalDate.now())
                .amountUsd(BigDecimal.ZERO)
                .build();

        assertThrows(
                InvalidPurchaseAmountException.class,
                () -> service.create(command)
        );

        verify(repository, never()).save(any());
    }
}