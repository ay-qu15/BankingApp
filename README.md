# BankingApp

A console-based banking application built in Java to demonstrate object-oriented design, layered architecture, repository abstraction, and persistence strategies. The project started with CSV-based storage and was later refactored into a Maven project with support for PostgreSQL persistence.

## Features

* Create and delete bank accounts
* Deposit and withdraw funds
* Transfer money between accounts
* Search for accounts
* Display all accounts
* Record transaction history
* Account locking after repeated failed withdrawal attempts
* Repository abstraction supporting multiple persistence implementations

## Technologies

* Java
* Maven
* PostgreSQL
* JDBC
* Git
* JUnit (test infrastructure)

## Project Structure

```text
src
├── main
│   ├── java
│   │   ├── model
│   │   ├── repository
│   │   ├── result
│   │   ├── service
│   │   ├── ui
│   │   └── Main.java
│   └── resources
└── test
    ├── java
    └── resources
```

## Architecture

The project follows a layered design:

* **Model** – Domain objects such as `BankAccount` and `Transaction`.
* **Repository** – Data access layer with interchangeable implementations.

  * CSV repositories
  * PostgreSQL repositories
* **Service** – Business logic for account management and transaction processing.
* **UI** – Console-based menu interface.

Repository interfaces separate business logic from data storage, allowing different persistence mechanisms without modifying the service layer.

## Persistence

Two persistence strategies are included:

* CSV files
* PostgreSQL database

The database schema is provided in:

```text
database/schema.sql
```

## Building

Compile the project using Maven:

```bash
mvn clean compile
```

Run the application:

```bash
mvn exec:java
```

Package the application:

```bash
mvn package
```
## Recent Improvements

### Database Migration

* Migrated account and transaction persistence from CSV files to PostgreSQL.
* Added a dedicated `DatabaseConnection` class using HikariCP for connection pooling.
* Moved database credentials to an external `config/database.properties` file and excluded it from Git.
* Removed the obsolete CSV repository implementations.

### Account Model Improvements

* Replaced `double` monetary values with `BigDecimal` to avoid floating-point precision issues.
* Added validation for account numbers, account holder names, and account balances.
* Added validation for deposit and withdrawal amounts.
* Added persistent account-locking state through `failed_withdrawal_attempts` and `locked` database columns.
* Added reconstruction of persisted account lock state when loading accounts.

### Repository Improvements

* Improved JDBC resource management using try-with-resources.
* Replaced `SELECT *` queries with explicit column selection.
* Extracted database-row mapping into reusable `mapRow()` methods.
* Improved repository error handling by propagating database failures instead of silently printing stack traces.
* Centralized database connection management through `DatabaseConnection`.
* Added `TransferRepository` and `PostgresTransferRepository`.

### Transfer Improvements

* Added validation for invalid transfer amounts and transfers to the same account.
* Added source and destination account lock checks.
* Implemented transfers as a single database transaction so that debiting the source, crediting the destination, and recording the transaction are atomic.
* A failed transfer now rolls back the entire database operation instead of potentially leaving accounts in an inconsistent state.

### Service Layer Improvements

* Added validation for account creation details against database field constraints.
* Improved transfer validation and business-rule handling.
* Updated the service layer to use the dedicated transfer repository.

### UI Improvements

* Refactored the large menu switch into dedicated handler methods.
* Added centralized account-number input validation.
* Added defensive amount parsing using `BigDecimal` instead of `Scanner.nextBigDecimal()`, preventing invalid user input from crashing the application.
* Avoided duplicate database queries when displaying accounts and transaction history.

### Code Quality

* Removed obsolete TODOs that were addressed during the refactoring.
* Improved separation of concerns between the UI, service, repository, and database layers.
* Added HikariCP/SLF4J-based database infrastructure.


## Author

Ayman Hassain
