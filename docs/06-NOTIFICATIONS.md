# Architectural Guide: Notifications

This document outlines the architecture for a robust, multi-channel notification system. The goal is to provide timely and relevant alerts to users about their account activity through the most appropriate channel.

## 1. Notification Channels

The system should support multiple delivery channels:

1.  **In-App / Real-time:** For instant alerts when the user is actively using the web or mobile application (e.g., "Your transfer was successful"). This provides immediate feedback.
2.  **Mobile Push Notifications:** For critical alerts when the user is not actively using the app (e.g., "A large withdrawal was made from your account"). This is essential for security.
3.  **Email:** For non-urgent, detailed information like monthly statements or policy updates.
4.  **SMS:** For critical alerts for users who may not have the mobile app or data access, or as a fallback/secondary channel for high-security warnings.

Users must be able to manage their notification preferences (e.g., opt-in/out of different types of alerts on different channels).

## 2. Architectural Components

An event-driven, decoupled architecture is strongly recommended.

### 2.1. Central `NotificationService`

A new microservice, the **`NotificationService`**, should be the central hub for all outgoing notifications. It should not be part of the main `ebank-api` monolith. This separation of concerns prevents notification delivery failures from impacting core banking operations.

**Responsibilities:**
- Expose a single, internal API endpoint (e.g., `POST /dispatch-notification`).
- Receive notification requests (events) from other services.
- Consult the `UserPreferencesService` to determine which channel(s) the user has enabled for that type of alert.
- Format the message for the target channel(s).
- Place the formatted message onto the appropriate message queue for delivery.

### 2.2. Message Queues

Using message queues (e.g., RabbitMQ, AWS SQS) to decouple the `NotificationService` from the actual delivery clients is crucial for resilience and scalability.

We should have a separate queue for each delivery channel:
- `push-notifications-queue`
- `email-queue`
- `sms-queue`

### 2.3. Delivery Clients

These are small, independent worker services that listen to a specific queue and handle the integration with the third-party delivery service.

- **`PushClient`**:
  - Listens to `push-notifications-queue`.
  - Integrates with **Firebase Cloud Messaging (FCM)** for Android and **Apple Push Notification Service (APNS)** for iOS.
  - Manages device tokens, which must be stored against a user's profile.
- **`EmailClient`**:
  - Listens to `email-queue`.
  - Integrates with an email delivery service like **SendGrid**, **Amazon SES**, or **Mailgun**.
- **`SmsClient`**:
  - Listens to `sms-queue`.
  - Integrates with an SMS gateway like **Twilio** or a local Mauritanian provider.

### 2.4. User Preferences

- The `User` entity in our database should be extended to store notification preferences.
- A new `NotificationPreferencesService` and corresponding API endpoints (`GET/PUT /api/user/me/notification-preferences`) are needed for users to manage their settings.

## 3. High-Level Workflow

1.  **Event Occurs:** A core banking service (e.g., `TransferService`) completes an action (e.g., a successful transfer).
2.  **Event Published:** The `TransferService` makes an asynchronous call to the `NotificationService`'s API with the event details (e.g., `{ userId: 123, eventType: "TRANSFER_SUCCESSFUL", data: { amount: 500, to: "John Doe" } }`).
3.  **Processing:** The `NotificationService` receives the event.
4.  **Preferences Checked:** It calls the `NotificationPreferencesService` to see how user 123 wants to be notified about successful transfers (e.g., Push: yes, Email: no).
5.  **Formatting:** It formats the message for a push notification.
6.  **Queuing:** It places the formatted message onto the `push-notifications-queue`.
7.  **Delivery:** The `PushClient` worker picks up the message from the queue, retrieves the user's device token, and sends the notification via FCM/APNS.

This architecture is highly scalable, resilient to third-party service outages (if the SMS gateway is down, it doesn't affect push notifications), and flexible enough to add new channels in the future.
