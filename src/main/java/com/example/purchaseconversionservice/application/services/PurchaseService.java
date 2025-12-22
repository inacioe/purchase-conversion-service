package com.example.purchaseconversionservice.application.services;

import com.example.purchaseconversionservice.application.commands.ConvertPurchaseCommand;
import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;
import com.example.purchaseconversionservice.application.exceptions.NoValidRateFoundException;
import com.example.purchaseconversionservice.application.exceptions.PurchaseNotFoundException;
import com.example.purchaseconversionservice.application.ports.in.PurchasePort;
import com.example.purchaseconversionservice.application.ports.out.ExchangeRateProvider;
import com.example.purchaseconversionservice.application.ports.out.PurchaseRepositoryPort;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseAmountException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseDateException;
import com.example.purchaseconversionservice.domain.model.ExchangeRate;
import com.example.purchaseconversionservice.domain.model.Purchase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Service
public class PurchaseService implements PurchasePort, ExchangeRateProvider {

    private final PurchaseRepositoryPort repository;
    private final ExchangeRateProvider exchangeRateProvider;
    public PurchaseService(PurchaseRepositoryPort repository, ExchangeRateProvider exchange) {
        this.exchangeRateProvider = exchange;
        this.repository = repository;
    }

    @Override
    public void create(CreatePurchaseCommand command) {
        validate(command);
        Purchase purchase = new Purchase(
                command.purchaseId(),
                command.description(),
                command.transactionDate(),
                command.amountUsd()
        );
        repository.save(purchase);
    }

    @Override
    public ConvertedPurchaseResponse convert(ConvertPurchaseCommand command) {
        log.info(
                "Converting purchase id={} to currency={}",
                command.purchaseId(), command.targetCurrency()
        );

        Purchase purchase = repository.findById(command.purchaseId())
                .orElseThrow(() -> new PurchaseNotFoundException(command.purchaseId()));

        LocalDate earliestAllowedRateDate = purchase.transactionDate().minusMonths(6);
        ExchangeRate rate = getRate(command.targetCurrency(),
                purchase.transactionDate(),
                earliestAllowedRateDate)
                .orElseThrow(() -> new NoValidRateFoundException(command.targetCurrency()));

        return ConvertedPurchaseResponse.builder()
                .id(purchase.id())
                .description(purchase.description())
                .transactionDate(purchase.transactionDate())
                .originalAmountUsd(purchase.amountUsd())
                .exchangeRate(rate.rate())
                .convertedAmount(returnConvertedAmount(rate.rate(), purchase.amountUsd())).build();
    }

    @Override
    public Optional<ExchangeRate> getRate(String currency, LocalDate purchaseDate, LocalDate notBefore) {
        return exchangeRateProvider.getRate(currency, purchaseDate, notBefore);
    }

    private BigDecimal returnConvertedAmount(BigDecimal rate, BigDecimal amountUsd) {
        return rate
                .multiply(amountUsd)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void validate(CreatePurchaseCommand command) {
        if (command.transactionDate().isAfter(LocalDate.now())) {
            throw new InvalidPurchaseDateException("Transaction date cannot be in the future.");
        }
        if (command.amountUsd().signum() <= 0) {
            throw new InvalidPurchaseAmountException("Amount must be greater than zero.");
        }
    }
}
