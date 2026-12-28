# Banking Management System

A console-based Banking Management System developed using **Core Java, JDBC, and MySQL**. This project demonstrates backend development fundamentals, database connectivity, secure PIN handling, and transaction management through real-world banking operations.

## Overview

The Banking Management System allows users to create bank accounts and perform essential banking operations through a menu-driven console interface. It uses JDBC to communicate with a MySQL database and follows a layered architecture to maintain clean and organized code.

## Features

- **Account Creation:** Register new bank accounts with customer details and a secure PIN.
- **PIN-Based Authentication:** Authenticate users using securely hashed PINs.
- **Deposit:** Deposit money into an existing account.
- **Withdrawal:** Withdraw money after checking the available balance.
- **Balance Inquiry:** View the current account balance.
- **Fund Transfer:** Transfer money between accounts with transaction management.
- **Transaction History:** View the latest 20 account transactions.
- **Account Closure:** Close an account when its balance is zero.
- **Input Validation:** Validate user inputs and banking operations.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| JDBC | Database connectivity |
| MySQL 8 | Relational database |
| Maven | Dependency and build management |
| PBKDF2 | Secure PIN hashing |
| Git & GitHub | Version control |
| VS Code | Development environment |

## Project Architecture

The project follows a layered architecture to separate application responsibilities.

```text
BankingManagementSystem/
│
├── database/
│   └── banking.sql
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/banking/
│       │       ├── config/
│       │       │   └── DBConnection.java
│       │       │
│       │       ├── model/
│       │       │   ├── Account.java
│       │       │   └── TransactionRecord.java
│       │       │
│       │       ├── dao/
│       │       │   ├── AccountDAO.java
│       │       │   └── TransactionDAO.java
│       │       │
│       │       ├── service/
│       │       │   └── BankingService.java
│       │       │
│       │       ├── util/
│       │       │   ├── PasswordUtil.java
│       │       │   └── ValidationUtil.java
│       │       │
│       │       └── Main.java
│       │
│       └── resources/
│           └── db.properties.example
│
├── pom.xml
├── .gitignore
└── README.md
```

### Architecture Explanation

- **Main:** Handles the console interface and user interactions.
- **Model:** Represents account and transaction data.
- **DAO (Data Access Object):** Handles database operations using JDBC.
- **Service:** Contains business logic and banking operations.
- **Config:** Manages database connectivity.
- **Util:** Contains PIN hashing and input validation utilities.

## Database Design

The application uses MySQL with two main tables:

### 1. Accounts

Stores customer account information, including account details, hashed PIN, and current balance.

### 2. Transactions

Stores transaction records such as deposits, withdrawals, and fund transfers.

Database schema is available in:

`database/banking.sql`

## Getting Started

### Prerequisites

Install the following:

- Java JDK 21
- MySQL Server 8
- Apache Maven
- Visual Studio Code or IntelliJ IDEA

### Step 1: Clone the Repository

```bash
git clone https://github.com/Mani02-11/Banking-Management-System.git
cd Banking-Management-System
```

### Step 2: Create the Database

Open MySQL Workbench or MySQL command line and execute:

```sql
SOURCE database/banking.sql;
```

Alternatively, open `database/banking.sql` in MySQL Workbench and execute the script.

### Step 3: Configure Database Credentials

Copy:

`src/main/resources/db.properties.example`

Create a new file in the same directory named:

`db.properties`

Configure your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/banking_db
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

Replace the username and password with your local MySQL credentials.

**Security Note:** Never upload `db.properties` or expose your database password on GitHub.

### Step 4: Build the Project

```bash
mvn clean compile
```

### Step 5: Run the Application

```bash
mvn exec:java
```

## Security and Database Concepts

This project implements several important backend development concepts:

- **PreparedStatement:** Uses parameterized SQL queries to reduce SQL injection risks.
- **Password Hashing:** Uses PBKDF2 with random salt instead of storing plain-text PINs.
- **Transaction Management:** Uses JDBC `commit()` and `rollback()` for reliable fund transfers.
- **Database Locking:** Uses row-level locking during fund transfers to protect concurrent balance updates.
- **Exception Handling:** Handles database and application errors.
- **Try-with-resources:** Manages JDBC resources safely.

## Key Learning Outcomes

- Practical understanding of Core Java and OOP concepts.
- Hands-on experience with JDBC and MySQL connectivity.
- Writing SQL queries and performing CRUD operations.
- Implementing database transaction management.
- Understanding DAO and layered architecture.
- Applying basic security practices in backend applications.
- Using Maven and Git for project management.

## Future Enhancements

- Convert the console application into a Spring Boot REST API.
- Implement JWT-based authentication and authorization.
- Add a web-based frontend.
- Introduce unit and integration testing.
- Add role-based access control and administrative features.



---

*This project was developed for learning and demonstrating Java backend development concepts. It is not intended for real banking or financial transactions.*
