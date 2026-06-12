# FirstClub Membership Service 🚀

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/redis-%23DD0031.svg?style=for-the-badge&logo=redis&logoColor=white)

A highly modular, event-driven, and scalable backend service for managing subscription-based membership programs. Built with Spring Boot, this service dynamically evaluates user orders to grant tiered benefits using robust Design Patterns.

## 🌟 Features

- **Dynamic Tier Evaluation:** Automatically assesses user orders against configurable tier thresholds using the **Strategy Pattern**.
- **Subscription Lifecycle Management:** Safely handles upgrades, downgrades, grace periods, and cancellations using the **State Pattern**.
- **Event-Driven Architecture:** Decouples checkout flow from tier evaluation via asynchronous Spring Application Events and the **Observer Pattern**.
- **High Concurrency Safety:** Employs Optimistic Locking (`@Version`) to prevent race conditions during concurrent upgrades.
- **Aggressive Caching:** Uses Redis (with an in-memory fallback) to cache read-heavy entities like Plans, Tiers, and Benefits.
- **Out-of-the-Box Demo:** Automatically seeds an in-memory H2 database with demo data upon startup.

## 🏗️ Architecture

The system is designed with strict adherence to the Open-Closed Principle and SOLID design principles.

### Key Entities
- **Plans:** Defines billing cycles (Monthly, Quarterly, Yearly).
- **Tiers:** Defines loyalty levels (Silver, Gold, Platinum).
- **Benefits:** Granular perks (Free Delivery, Early Access) mapped dynamically to Tiers via `TierBenefit`.
- **Subscriptions:** Links a User to a Plan and Tier.

### Design Patterns Used
1. **Strategy Pattern (`TierEvaluationStrategy`)**: Makes tier qualification logic (e.g., Order Count vs. Total Spend) entirely extensible.
2. **Factory Pattern (`SubscriptionPlanFactory`)**: Centralizes the complex logic of calculating start/end dates for new subscriptions.
3. **State Pattern (`SubscriptionState`)**: Governs strict business rules for transitioning between Active, Grace, Cancelled, and Expired states.
4. **Observer Pattern (`TierChangeNotifier`)**: Alerts external systems (like Email or Support) when a user's tier upgrades.

## 🚀 Getting Started

### Prerequisites
- **Java 17+**
- Maven (Using the included wrapper `mvnw.cmd` or `./mvnw`)

### Running the Application Locally
1. Clone the repository.
2. Open your terminal in the root directory.
3. Boot up the server:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(On Windows, use `.\mvnw.cmd spring-boot:run`)*

The application will start on `http://localhost:8080`. An embedded H2 database is automatically populated with demo plans, tiers, and users.

## 🧪 Testing

The service comes with a comprehensive test suite (39 automated tests) covering unit logic, integration flows, and simulated concurrent race conditions.

```bash
./mvnw clean test
```

## 📚 API Documentation

Here are the primary functional endpoints available out of the box:

### Browse Configurations
- **`GET /api/v1/plans`**: Fetch all available subscription plans.
- **`GET /api/v1/tiers`**: Fetch all tiers with their associated benefits.

### Manage Subscriptions
- **`POST /api/v1/subscriptions`**: Subscribe a user.
  ```json
  { "userId": 1, "planId": 1 }
  ```
- **`GET /api/v1/subscriptions/{userId}`**: Get a user's active subscription.
- **`PUT /api/v1/subscriptions/{userId}/upgrade`**: Upgrade the current plan.
- **`POST /api/v1/subscriptions/{userId}/cancel`**: Cancel the subscription.

### External Events
- **`POST /api/v1/events/order-completed`**: Simulates a webhook from an external Checkout Service. Triggers async tier re-evaluation.
  ```json
  { "userId": 1, "externalOrderId": "ORD-789", "orderValue": 550.00 }
  ```

---
*Developed as part of the FirstClub Membership Program.*
