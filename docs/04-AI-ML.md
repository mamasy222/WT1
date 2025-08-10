# Architectural Guide: Artificial Intelligence & Machine Learning (AI/ML)

This document outlines potential applications and high-level architectures for integrating AI/ML features into the e-banking platform to enhance user experience, automate support, and improve security.

## 1. Use Case 1: AI-Powered Chatbot / Virtual Assistant

A chatbot can handle a large volume of common customer inquiries, freeing up human agents for more complex issues.

### 1.1. Capabilities

- **Tier 1 (Informational):** Answering FAQs (e.g., "What are your branch hours?", "What is the fee for a wire transfer?").
- **Tier 2 (Personalized Queries):** Accessing user data via APIs to answer questions like "What is my account balance?" or "Show me my last 5 transactions."
- **Tier 3 (Transactional):** Performing actions on the user's behalf, such as "Transfer 500 MRU to my savings account."

### 1.2. Architecture

A modular architecture is recommended.

1.  **Chat Interface:** This is the UI component in the web and mobile apps.
2.  **Messaging Platform:** A central messaging service (e.g., built with WebSockets) that routes messages between the user and the bot.
3.  **NLP Service (The "Brain"):** This is the core of the chatbot. It's responsible for Natural Language Processing.
    - **Intent Recognition:** Understanding what the user wants (e.g., `intent:check_balance`).
    - **Entity Extraction:** Pulling out key pieces of information (e.g., `entity:amount:500`, `entity:account:savings`).
    - **Options for NLP Service:**
      - **Third-Party Service (Recommended to start):** Google Dialogflow, Amazon Lex, Rasa. These provide powerful, pre-trained models and are faster to implement.
      - **Custom Model:** For maximum control and data privacy, a custom model could be trained (e.g., using spaCy, RASA NLU). This is a significant ML engineering effort.
4.  **Bot Fulfillment Service:** This is a backend service (`ebank-bot-service`) that acts on the recognized intent.
    - It receives the structured data from the NLP Service (e.g., `intent:transfer_funds`, `amount:500`).
    - It calls the existing internal banking APIs (`TransferService`, `AccountService`) to securely perform the requested action.
    - It formats the response and sends it back to the user via the messaging platform.

**Security:** The fulfillment service must be treated as a trusted internal client. All actions must be performed through the existing, secured service layer to enforce user permissions and business logic.

## 2. Use Case 2: Personalized Financial Management & Fraud Detection

By analyzing transaction data, we can provide valuable insights to users and enhance security.

### 2.1. Capabilities

- **Spending Analysis:** Automatically categorizing transactions (e.g., "Groceries", "Transport", "Entertainment") and showing users where their money is going.
- **Budgeting Tools:** Helping users set budgets per category and alerting them when they are close to exceeding them.
- **Anomaly Detection:** Identifying unusual transactions that may be fraudulent (e.g., a large purchase in a foreign country).

### 2.2. Architecture

This requires a data-centric approach, likely separate from the main transactional application database.

1.  **Data Pipeline (ETL):**
    - An **E**xtract, **T**ransform, **L**oad process is needed to move data from the production PostgreSQL database into a dedicated analytical datastore (e.g., a data warehouse like BigQuery, Redshift, or a data lake).
    - This pipeline should run periodically (e.g., nightly).
    - During the **T**ransform step, data is cleaned, anonymized where necessary, and enriched (e.g., using a merchant category code to assign a spending category).
2.  **Machine Learning Models:**
    - **Categorization Model:** A classification model (e.g., a neural network or gradient-boosted tree) is trained on labeled transaction data to predict the category for new transactions.
    - **Anomaly Detection Model:** An unsupervised learning model (e.g., Isolation Forest, Autoencoder) is trained to learn a user's normal spending patterns. It can then score new transactions based on how much they deviate from this pattern.
3.  **Insight Service:**
    - A new backend service (`ebank-insights-service`) reads the outputs of the ML models from the analytical datastore.
    - It provides APIs for the frontend to consume, e.g., `GET /api/insights/spending-summary`.
    - For real-time fraud detection, the anomaly detection model could be deployed as a microservice that the main transaction processing flow calls for a risk score before approving a transaction.

This is a data engineering and data science-heavy feature that should be developed by a specialized team after the core banking functionalities are mature.
