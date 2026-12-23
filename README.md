# LedgerBank

A banking application built with Java and Spring Boot. It models account operations and provides a monthly view of money in, money out, and net cash flow.

## Features
- User registration and login
- Secure account access using Spring Security
- Balance tracking for checking and savings accounts
- Deposit and withdrawal operations
- Transfers between account types and between users
- Transaction history viewing
- Transaction search and filtering by description, type, and date range
- Monthly cash-flow summary that counts external activity and excludes transfers between a user's own accounts
- Authenticated password changes

## Tech Stack
- Java
- Spring Boot
- Thymeleaf
- MySQL
- Bootstrap
- Maven

## How It Works
The application follows a simple account workflow: a user creates an account and logs in with secure credentials, then views balances, records deposits and withdrawals, or transfers funds. Every operation is recorded as a transaction. The dashboard summarizes monthly cash flow; transaction history can be searched and filtered by type and date. Transfers between a user's checking and savings accounts do not count as income or expenses, avoiding double-counting internal movement.

## Getting Started
### Prerequisites
- MySQL

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/mohamedaradaib/LedgerBank.git && cd LedgerBank
   ```
2. Create the database and load its schema:
   ```bash
   mysql -u root -p -e "CREATE DATABASE bankdb"
   mysql -u root -p bankdb < src/main/resources/static/mysql/SQLScript.txt
   ```
3. Set these database connection variables and activate the `mysql` profile:
   ```text
   DB_URL=jdbc:mysql://<MYSQL_HOST>:<MYSQL_PORT>/bankdb
   DB_USERNAME=<MYSQL_USER>
   DB_PASSWORD=<MYSQL_PASSWORD>
   DB_DIALECT=org.hibernate.dialect.MySQLDialect
   ```

### Run the application:
```bash
./mvnw spring-boot:run
```

## Live Demo

## Screenshots

## License
Distributed under the MIT License. See [LICENSE](./LICENSE) for more information.