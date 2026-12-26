# LedgerBank

LedgerBank is a Java and Spring Boot banking application for managing checking and savings accounts, deposits, withdrawals, and transactions.

## Features
- Account registration and secure sign-in
- Checking and savings account balance tracking
- Funds deposited into or withdrawn from accounts
- Internal transfers between account types
- Member-to-member fund transfers
- Password changes for signed-in users
- Full transaction history with search and filtering
- Monthly cash-flow reporting with net income and expenses

## Tech Stack
- Java
- Spring Boot
- Thymeleaf
- PostgreSQL
- Bootstrap
- Maven

## How It Works
The application follows a simple account workflow: a user creates an account and logs in with secure credentials, then views balances, records deposits and withdrawals, or transfers funds. Every operation is recorded as a transaction. The dashboard summarizes monthly cash flow; transaction history can be searched and filtered by type and date. Transfers between a user's checking and savings accounts do not count as income or expenses, avoiding double-counting internal movement.

## Getting Started
### Prerequisites
- PostgreSQL

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/mohamedaradaib/LedgerBank.git 
   cd LedgerBank
   ```
2. Set up PostgreSQL:
   ```bash
   createuser -P database
   createdb -O database database
   ```
3. Set the database credentials:
   ```text
   DB_URL=jdbc:postgresql://<POSTGRES_HOST>:<POSTGRES_PORT>/database
   DB_USERNAME=database
   DB_PASSWORD=<POSTGRES_PASSWORD>
   ```
   Configure PostgreSQL with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, then run `docker compose up --build`.

### Run the application:
```bash
./mvnw spring-boot:run
```

## Live Demo

## Screenshots

## License
Distributed under the MIT License. See [LICENSE](./LICENSE) for more information.