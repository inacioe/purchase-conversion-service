package com.example.purchaseconversionservice;

import com.example.purchaseconversionservice.external.clients.TreasuryApiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(TreasuryApiProperties.class)
public class PurchaseConversionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PurchaseConversionServiceApplication.class, args);
	}

}
