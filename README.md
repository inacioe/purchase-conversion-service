# Purchase Conversion Service

## Overview

This service allows users to store purchase transactions in USD and retrieve them converted to another country’s currency using historical exchange rates provided by the US Treasury Reporting Rates of Exchange API.

The application was designed with a production-oriented mindset, focusing on clean architecture, testability, and clear separation of concerns.

---

## Architecture

The project follows a Hexagonal Architecture (Ports & Adapters) approach:

- domain → core business
- application → use cases, services, ports, commands
- external → controllers, persistence, external API clients


### Key principles
- Business logic is isolated from infrastructure concerns
- External systems are accessed via ports
- Adapters handle mapping and integration details
- The domain remains framework-agnostic

---

## Features

### 1. Store Purchase Transactions
- Accepts a purchase description, transaction date, and USD amount
- Validates input according to business rules
- Persists purchases with a generated unique identifier

### 2. Convert Purchases to Another Currency
- Converts stored purchases using historical exchange rates
- Uses the most recent valid rate on or before the purchase date
- Enforces a 6-month lookup window
- Returns conversion details including the exchange rate used

---

## API Endpoints

### Create Purchase

**POST** `/purchases`

Creates and stores a purchase transaction.

#### Request body
```json
{
  "description": "Coffee",
  "transactionDate": "2025-01-15",
  "amountUsd": 64.25
}
```

### Validation rules

`description`: required, max 50 characters

`transactionDate`: valid ISO date (yyyy-MM-dd)

`amountUsd`: positive value, up to 2 decimal places

### Response

201 Created
```json
"7f9d9b3a-2b3c-4f7c-9c6b-8c3e9d6c9e21"
```
The response body contains the generated purchase identifier.

### Convert Purchase

POST `/purchases/{id}/convert?targetCurrency=GBP`

Converts a stored purchase to the specified target currency.

### Path parameters

- `id`: UUID of the purchase

### Query parameters

- `targetCurrency`: ISO currency code (e.g. `EUR`, `GBP`, `BRL`)

### Successful response

200 OK
```json
{
  "id": "7f9d9b3a-2b3c-4f7c-9c6b-8c3e9d6c9e21",
  "description": "Coffee",
  "transactionDate": "2025-01-15",
  "originalAmountUsd": 64.25,
  "exchangeRate": 0.744,
  "convertedAmount": 47.80
}
```
### Error Responses

#### Purchase not found

Returned when the purchase ID does not exist.

`404 Not Found`
```json
{
  "message": "Purchase not found for id: 7f9d9b3a-2b3c-4f7c-9c6b-8c3e9d6c9e21"
}
```
### Unsupported currency

Returned when the target currency is not supported.

`400 Bad Request`

```json
{
  "message": "Currency not supported: XYZ"
}
```

### No valid exchange rate found

Returned when no exchange rate is available within the allowed 6-month window.

`422 Unprocessable Entity`
```json
{
  "message": "No valid exchange rate found for currency: GBP"
}
```

### Currency Conversion Logic

- Exchange rates are retrieved from the US Treasury Reporting Rates of Exchange API
- The service selects:
  - the most recent rate
  - with `effective_date` less than or equal to the purchase date
  - within the last six months
- If no valid rate is found, the conversion fails

### Currency Mapping Strategy

This limitation exists because the US Treasury API does not expose ISO currency codes as unique identifiers.  
To avoid ambiguous results (for example, multiple entries for "Pound"), the service maps ISO currency codes internally to the `country_currency_desc` field provided by the Treasury API.

The mapping is isolated within the external adapter and can be safely extended in the future to support additional currencies.

### Supported Currencies

At the moment, the service supports the following target currencies:

| ISO Code | Country / Currency Description |
|--------|----------------------------------|
| BRL    | Brazil – Real                    |
| EUR    | Euro Zone – Euro                 |
| JPY    | Japan – Yen                      |
| GBP    | United Kingdom – Pound           |

### Running the Application
### Prerequisites

- Java 17 or higher

- Gradle
- Docker

### Run locally
   ```bash
./gradlew build
./gradlew runLocal
   ```
### Run tests
   ```bash
./gradlew test
   ```

### Technologies Used

- Java 17

- Spring Boot

- Spring Data JPA

- Flyway

- PostgreSQL

- Lombok

- JUnit 5

- Mockito
