# Architectural Guide: Third-Party APIs (Open Banking)

This document outlines the architecture for building a secure Open Banking API, which allows trusted third-party providers (TPPs) to access customer data and initiate payments on their behalf, with explicit customer consent.

## 1. Core Principles

- **Security First:** The Open Banking API is a direct, secure gateway to customer data. It must be protected with the highest level of security, exceeding even the standards of our primary customer-facing API.
- **Explicit Consent:** No data is ever shared without explicit, logged, and revokable consent from the customer.
- **Granular Permissions:** TPPs should only be granted access to the specific data or actions they need, for the duration the user allows. This is managed via OAuth2 scopes.
- **Compliance:** The entire system must be designed in accordance with the regulations set by the Central Bank of Mauritania (BCM) regarding data sharing, privacy, and consumer protection.

## 2. Architectural Components

### 2.1. API Gateway

A dedicated, hardened **API Gateway** must be the single entry point for all TPP traffic. It should not be the same gateway used for our own frontend applications.

**Responsibilities of the API Gateway:**
- **Request Validation:** Validating all incoming requests against a strict OpenAPI/Swagger schema.
- **Rate Limiting & Throttling:** Protecting our backend services from abuse and denial-of-service attacks.
- **Authentication:** Validating the TPP's identity (e.g., via Mutual TLS with client certificates).
- **Logging & Auditing:** Maintaining a detailed, immutable log of every single request and response for security and compliance audits.

### 2.2. OAuth2 Authorization Server

Our existing OAuth2 Authorization Server will be extended to support the Open Banking flow.

- **Dynamic Client Registration:** TPPs that are certified by the BCM should be able to register as clients with our authorization server through a defined, secure process.
- **Granular Scopes:** We will define a set of very specific scopes for different actions, for example:
  - `accounts:read:basic`: View list of accounts.
  - `accounts:read:detail`: View account numbers and balances.
  - `transactions:read:history`: Read transaction history for an account.
  - `payments:initiate`: Initiate a payment from a user's account.
- **Consent Management UI:** We must build a secure web interface where our users are redirected to approve or deny a TPP's request. This screen must clearly state:
  - Which TPP is making the request.
  - Exactly what data they are requesting (based on the scopes).
  - For how long they will have access.

### 2.3. Consent Management System

A new set of database entities and services are required to manage consent.

- **`ThirdPartyProvider` Entity:** Stores information about registered TPPs.
- **`Consent` Entity:** A critical entity that records the user's approval.
  - `id`: Long
  - `user`: ManyToOne to `User`
  - `tpp`: ManyToOne to `ThirdPartyProvider`
  - `scopes`: A list of granted scopes (e.g., `["accounts:read:basic", "transactions:read:history"]`)
  - `status`: String ("AWAITING_AUTHORIZATION", "AUTHORIZED", "REVOKED", "EXPIRED")
  - `createdAt`, `expiresAt`: Timestamps

### 2.4. Dedicated API Endpoints

The Open Banking APIs should be separate from our internal APIs (e.g., prefixed with `/external/v1`).

- `GET /external/v1/accounts`
- `GET /external/v1/accounts/{accountId}/balance`
- `POST /external/v1/payments`

Each endpoint's implementation in the controller must be explicitly tied to an OAuth2 scope. Spring Security provides annotations for this (e.g., `@PreAuthorize("hasAuthority('SCOPE_transactions:read:history')")`).

## 3. High-Level Workflow (Account Information)

1.  **Initiation:** The customer starts a process on the TPP's app (e.g., a budgeting app).
2.  **Redirect:** The TPP redirects the customer to our bank's Authorization Server with a request for specific scopes.
3.  **Authentication:** Our bank authenticates our customer using our standard login process.
4.  **Consent:** Our bank displays the consent screen, detailing the TPP's request.
5.  **Approval:** The customer approves the request. A `Consent` object is created and stored.
6.  **Authorization Code:** The Authorization Server redirects the customer back to the TPP with an authorization code.
7.  **Token Exchange:** The TPP exchanges the authorization code for an access token. This token has the specific scopes the user consented to embedded within it.
8.  **API Call:** The TPP can now use this access token to call our external API endpoints. The API Gateway and our resource server will validate the token and its scopes on every call.

This architecture provides a secure and compliant foundation for participating in an Open Banking ecosystem.
