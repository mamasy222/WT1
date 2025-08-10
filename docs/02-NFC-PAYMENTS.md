# Architectural Guide: NFC (Contactless) Payments

This document provides a high-level architectural overview for enabling NFC contactless payments through the e-banking mobile applications.

## 1. Core Principle: Leverage Platform Services

It is critical to understand that our application does **not** handle NFC communication directly. Doing so would be incredibly complex and would not be compliant with security standards.

Instead, we must integrate with the native, secure NFC payment ecosystems provided by the mobile platform owners:
- **iOS:** Apple Pay
- **Android:** Google Pay

The user's experience will be to "add" their bank card from our app to their phone's native wallet. The payment itself happens via the wallet, not our app.

## 2. The Role of Our Backend: Tokenization

The primary responsibility of our backend is to support the **tokenization** process. Tokenization is the process of replacing a sensitive Primary Account Number (PAN) of a credit or debit card with a non-sensitive equivalent, known as a "token".

This token is specific to the device and cannot be used outside of it, which is the foundation of mobile payment security.

### Integration with Payment Schemes (Visa/Mastercard)

To enable tokenization, our bank must integrate with the tokenization services provided by the major card networks:
- **Visa:** Visa Token Service (VTS)
- **Mastercard:** Mastercard Digital Enablement Service (MDES)

This is a significant, compliance-heavy integration project that is separate from the day-to-day application development.

### Tokenization Workflow

1.  **User Request:** The user, inside our mobile app, taps a button like "Add to Apple/Google Wallet".
2.  **SDK Invocation:** Our mobile app uses the native SDKs (Apple's `PassKit` or Google's `Pay API`) to initiate the process.
3.  **Authentication:** The user authenticates themselves within our app.
4.  **Backend Request:** Our app sends the card details and authentication proof to our backend.
5.  **VTS/MDES Call:** Our backend, acting as a "Token Requestor", makes a secure API call to the relevant service (VTS or MDES) to request a token for that card and device.
6.  **Token Provisioning:** The token service securely provisions the token to the device's secure element via the platform's wallet infrastructure. Our backend is notified of the result.

## 3. Payment Processing

When a user makes a payment at a contactless terminal:
1.  The payment terminal receives the device-specific token, not the real card number.
2.  This token is routed through the payment network to Visa/Mastercard.
3.  The token service de-tokenizes the number, revealing the real PAN, and forwards a standard authorization request to our bank's payment processing system.
4.  Our system processes the authorization just like a normal card transaction.

## 4. Architectural Components

- **Mobile App (`android-app`, `ios-app`):**
  - Must integrate the respective native payment SDKs (`PassKit` on iOS, `Google Pay SDK` on Android).
  - Needs UI flows for users to select a card and initiate the "Add to Wallet" process.

- **Backend (`ebank-api`):**
  - A new `TokenizationController` (`POST /api/cards/{cardId}/tokenize`) will be needed to handle tokenization requests from the mobile apps.
  - A new `TokenizationService` will encapsulate the complex logic of communicating with VTS/MDES. This service must be extremely secure and compliant with PCI DSS standards.

## 5. Summary of Responsibilities

- **Our App:** Initiates the process of adding a card to the native wallet.
- **Apple/Google:** Manages the secure storage of the token on the device and handles the NFC transaction at the point of sale.
- **Our Backend:** Integrates with Visa/Mastercard to request the token and processes the resulting financial transaction.

This is a major feature that requires close collaboration with card networks and adherence to strict security and compliance protocols.
