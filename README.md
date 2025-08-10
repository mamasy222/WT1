# Mauritanian E-Banking Application

This repository contains the foundational architecture and core backend services for a modern e-banking platform designed for the Mauritanian market. This project was architected and built by Jules, your AI software engineer.

## Project Overview

This is a comprehensive banking application platform that includes:
- A secure, multi-module backend built with **Java and Spring Boot**.
- A placeholder for a web frontend built with **Angular**.
- Placeholders for native mobile apps for **iOS (Swift)** and **Android (Java/Kotlin)**.
- Detailed architectural guides for implementing advanced features.

The backend provides core banking functionalities including user management, account viewing, transaction history, and funds transfers, all secured by **OAuth2 and OpenID Connect**.

## Project Structure

The repository is organized into the following top-level directories:

- `/ebank-api`, `/ebank-core`, `/ebank-security`: The multi-module Spring Boot backend application.
- `/frontend`: The Angular web application project.
- `/android-app`: A placeholder for the native Android application.
- `/ios-app`: A placeholder for the native iOS application.
- `/docs`: Detailed architectural guides for advanced features like Bill Payments, NFC, Open Banking, AI/ML, Blockchain, and Notifications.

---

## Backend Quickstart

### Prerequisites

1.  **Java 17** or higher.
2.  **Apache Maven**.
3.  **PostgreSQL Database**: A running instance of PostgreSQL.

### Configuration

1.  Create a database in PostgreSQL (e.g., `ebank_db`).
2.  Update the database connection details in `ebank-api/src/main/resources/application.properties`:
    ```properties
    spring.datasource.url=jdbc:postgresql://localhost:5432/ebank_db
    spring.datasource.username=your_postgres_user
    spring.datasource.password=your_postgres_password
    ```

### Running the Application

The main runnable application is in the `ebank-api` module.

1.  Navigate to the root directory of the project.
2.  Build the entire project using Maven:
    ```bash
    mvn clean install
    ```
3.  Navigate to the API module and run the Spring Boot application:
    ```bash
    cd ebank-api
    mvn spring-boot:run
    ```
The backend server will start on `http://localhost:8080`.

### Test User

The application includes a `CommandLineRunner` that creates a test user and sample data for demonstration purposes.

- **Username:** `testuser`
- **Password:** `password`

This user has two accounts (Savings and Checking) with several sample transactions.

### Key API Endpoints

- **Authentication:**
  - `POST /oauth2/token`: Obtain an access token (use a client like Postman to simulate the OAuth2 flow).
  - `POST /api/auth/signup`: Register a new user.
- **User:**
  - `GET /api/user/me`: Get details for the logged-in user.
- **Accounts:**
  - `GET /api/accounts`: Get a list of accounts for the logged-in user.
  - `GET /api/accounts/{id}`: Get details and a mini-statement for a specific account.
  - `GET /api/accounts/{id}/transactions`: Get a paginated transaction history.
- **Transfers:**
  - `POST /api/transfers`: Execute a fund transfer between internal accounts.

---

This project provides a solid foundation for a full-featured, secure, and scalable banking platform. For next steps, refer to the guides in the `/docs` directory.
