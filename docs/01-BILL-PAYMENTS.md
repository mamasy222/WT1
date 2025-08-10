# Architectural Guide: Bill Payments

This document outlines the proposed architecture for implementing a bill payment feature within the e-banking application.

## 1. Core Concepts

The bill payment system must be designed to be flexible and scalable, allowing for easy integration with multiple billers in Mauritania (e.g., utilities like SOMELEC, SNDE, mobile operators, etc.).

The core idea is to build a "biller aggregator" model within our application. This means our application will provide a unified interface for paying different types of bills, while the backend handles the specific integrations with each biller's system.

## 2. Biller Integration Strategy

- **Direct Integration:** For major billers that provide modern REST APIs, we can integrate directly. This gives us more control but requires more development effort per biller.
- **Third-Party Aggregator:** In Mauritania, it's common to use a payment aggregator service (e.g., GIMTEL or a similar provider) that already has connections to multiple billers. This is the recommended approach as it significantly reduces complexity. We would have a single integration point to manage.

**Action Item:** Research and identify the leading bill payment aggregator in Mauritania and obtain their API documentation.

## 3. Database Schema Extensions

To support this feature, we need to extend our database schema with the following entities in the `ebank-core` module:

- **`Biller`**: Represents a company that issues bills.
  - `id`: Long
  - `name`: String (e.g., "SOMELEC - Electricity")
  - `billerCode`: String (A unique code for the biller)
  - `category`: String (e.g., "Utilities", "Telecom")

- **`Bill`**: Represents a specific bill for a user. Some billers allow fetching bill details before payment.
  - `id`: Long
  - `biller`: ManyToOne to `Biller`
  - `user`: ManyToOne to `User`
  - `billReference`: String (e.g., invoice number, meter number)
  - `amount`: BigDecimal
  - `dueDate`: Instant
  - `status`: String (e.g., "UNPAID", "PAID")

- **`BillPaymentTransaction`**: A specialized transaction type to record the payment. This could be a new entity or a specialized type in our existing `Transaction` entity. Using a dedicated entity is cleaner.
  - `id`: Long
  - `transaction`: OneToOne to a base `Transaction` record.
  - `bill`: ManyToOne to `Bill`.
  - `paymentStatus`: String ("PENDING", "SUCCESSFUL", "FAILED")
  - `confirmationCode`: String (The code returned by the biller on successful payment)

## 4. API Design

The following endpoints should be added to a new `BillController`:

- **`GET /api/billers`**: Returns a list of all supported billers.
- **`POST /api/bills/query`**: (Optional, depends on biller capability) Allows a user to query for an outstanding bill.
  - **Request:** `{ "billerCode": "SOMELEC", "billReference": "12345678" }`
  - **Response:** Bill details (amount, due date).
- **`POST /api/bills/pay`**: The core endpoint to execute a payment.
  - **Request:** `{ "fromAccountId": 123, "billerCode": "SOMELEC", "billReference": "12345678", "amount": 500.00 }`
  - **Response:** A transaction confirmation with a "PENDING" status.

## 5. Payment Workflow (State Machine)

The payment process should be asynchronous and managed by a state machine.

1.  **`PENDING`**: When the user initiates the payment via `/api/bills/pay`, our system debits the user's account and creates a `BillPaymentTransaction` with a `PENDING` status.
2.  **Integration Call**: A background job or message queue worker picks up the pending payment and makes the API call to the external biller/aggregator.
3.  **`SUCCESSFUL`**: If the biller confirms the payment, the status is updated to `SUCCESSFUL`, and a confirmation code is stored. A notification is sent to the user.
4.  **`FAILED`**: If the biller rejects the payment (or the integration fails), the status is updated to `FAILED`. The debited amount must be **refunded** to the user's account in a compensating transaction. A notification is sent to the user explaining the failure.

This asynchronous, state-driven approach ensures the system is resilient and can handle failures in external systems without losing user funds.
