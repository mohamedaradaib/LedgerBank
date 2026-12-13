# LedgerBank

LedgerBank is a small-business cash-flow demo built with Java and Spring Boot. It models account operations and provides a monthly view of money in, money out, and net cash flow. The project is aimed at the finance and insurance ecosystem that is a major part of the Des Moines metro, while also demonstrating financial workflows useful to local service businesses.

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

The app uses simulated transactions; it does not connect to real banks or process real money.

## Tech Stack
- Java
- Spring Boot
- Thymeleaf
- MySQL
- Bootstrap
- Maven

## How It Works
The application follows a simple account workflow: a user creates an account and logs in with secure credentials, then views balances, records deposits and withdrawals, or transfers funds. Every operation is recorded as a transaction. The dashboard summarizes monthly cash flow; transaction history can be searched and filtered by type and date. Transfers between a user's checking and savings accounts do not count as income or expenses, avoiding double-counting internal movement.

## Portfolio focus

Alongside the collaborative editor and team workflow tracker, LedgerBank adds a distinct business domain and Java/Spring experience: authenticated user flows, relational persistence, transactional balance updates, and financial reporting. It is a portfolio prototype rather than accounting or banking software.

## Getting Started
### Prerequisites
- MySQL only if using the optional MySQL profile

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/mohamedaradaib/LedgerBank.git
   cd LedgerBank
   ```

2. By default, the app uses an in-memory H2 database for local development. To use local MySQL, create the database and tables:
   ```sql
   CREATE DATABASE bankdb;
   ```
   Then, from the project root, run `mysql -u root -p bankdb < src/main/resources/static/mysql/SQLScript.txt`.

3. Set `DB_USERNAME` and `DB_PASSWORD` in your environment. Optionally set `DB_URL` if MySQL is not at `localhost:3306/bankdb`.

### Run the application:
1. Run command in terminal:
   ```
   ./mvnw spring-boot:run
   ```

   To run with MySQL, activate the `mysql` profile: `SPRING_PROFILES_ACTIVE=mysql ./mvnw spring-boot:run`.

2. Then open the Springboot localhost URL:
   ```
   http://localhost:8080
   ```

## Live Demo
[https://ledgerbank-production.up.railway.app/](https://ledgerbank-production.up.railway.app/)

## Screenshots
![alt text](image.png)

![alt text](image-1.png)

![alt text](image-2.png)

![alt text](image-3.png)

![alt text](image-4.png)

## License
Distributed under the MIT License. See [LICENSE](./LICENSE) for more information
