# DineFlow

**QR-based restaurant ordering and management platform**

DineFlow is a full-stack restaurant management system designed to digitize the dine-in experience, from table-based QR ordering to order fulfillment, billing, payments, and restaurant operations. It enables customers to access a restaurant's menu without creating an account and gives restaurant owners a centralized interface for managing their operations.

**Project status:** Active development. Core backend workflows have been implemented and manually tested through REST APIs. The React frontend has been initialized; the user interfaces and end-to-end integration are under development. Payments currently use a simulated success flow, not a live payment gateway.

## Table of Contents

- [Overview](#overview)
- [Features and Implementation Status](#features-and-implementation-status)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Core Workflows](#core-workflows)
- [Data Model](#data-model)
- [Security and Business Rules](#security-and-business-rules)
- [Repository Structure](#repository-structure)
- [API Overview](#api-overview)
- [Getting Started](#getting-started)
- [Testing and Development Workflow](#testing-and-development-workflow)
- [Roadmap](#roadmap)
- [Contributing](#contributing)

## Overview

Traditional dine-in ordering often relies on printed menus, manual order collection, and separate processes for billing and table management. DineFlow brings these workflows into a single application.

The system is designed around two user-facing experiences:

| Restaurant owner | Customer |
| --- | --- |
| Register and authenticate a restaurant account | Scan a table-specific QR code |
| Manage categories, menu items, and availability | Browse the restaurant's public menu |
| Manage tables and generate QR codes | Start or resume a table dining session |
| View orders and manage fulfillment | Place orders and view order details |
| Manage dining sessions and access revenue metrics | Retrieve the bill and initiate payment |

The backend supports multiple restaurant accounts with restaurant-scoped business data. Customers do not need restaurant-owner credentials to access the public ordering workflow.

Beyond its functional requirements, DineFlow is an engineering project intended to evolve through maintainable architecture, secure API design, automated testing, containerization, deployment, and operational monitoring. Infrastructure choices will be driven by actual requirements rather than added solely for complexity.

## Features and Implementation Status

The following status describes backend capabilities unless otherwise noted.

| Module | Capabilities | Status |
| --- | --- | --- |
| Authentication | Restaurant registration, login, password hashing, JWT authentication | Implemented |
| Restaurant account | Restaurant profile operations | Implemented |
| Category management | Create, retrieve, update, and delete restaurant-specific categories | Implemented |
| Menu management | Menu items, pricing, food type, images via URL, and availability | Implemented |
| Table management | Manage restaurant tables and table details | Implemented |
| QR code generation | Generate table-specific QR codes using a configurable destination URL | Implemented |
| Public menu | Customer-facing categories and available menu items | Implemented |
| Dining sessions | Create or reuse active sessions; owner-authorized manual closure | Implemented |
| Ordering | Session-based orders, order items, price snapshots, and totals | Implemented |
| Order management | Owner-scoped listing, status filtering, active orders, today's orders, details, and status transitions | Implemented |
| Billing | Calculate bills for dining sessions | Implemented |
| Payments | Simulated payment processing and automatic session closure on success | Implemented (simulation) |
| Owner analytics | Revenue metrics including today's, monthly, and average daily revenue | Implemented |
| Frontend | React, Vite, and ESLint project setup | Initialized; UI pending |
| Live payment processing | External payment gateway and verified payment events | Planned |
| Production infrastructure | Automated quality checks, containers, CI/CD, deployment, and observability | Planned |

## Technology Stack

| Area | Technologies | Purpose |
| --- | --- | --- |
| Backend | Java, Spring Boot | Application and business logic |
| API | Spring Web, REST, JSON | Client-server communication |
| Persistence | Spring Data JPA, Hibernate | Entity mapping and database operations |
| Database | MySQL | Relational data storage |
| Security | Spring Security, JWT, password encoding (BCrypt) | Authentication and authorization |
| Validation | Jakarta Bean Validation | Request validation |
| Build | Maven | Dependency management, compilation, and packaging |
| Utilities | Lombok, QR code generation | Reduce boilerplate and support table-based ordering |
| Frontend | JavaScript, React, Vite, HTML, CSS | User interface development |
| Frontend quality | ESLint, npm | Static analysis and package management |
| Development | Git, GitHub, Postman, IntelliJ IDEA / VS Code | Version control, API testing, and development |

The backend was developed with Java 21 and Spring Boot (4.1.0 in the later development setup). The backend `pom.xml` and frontend `package.json` / `package-lock.json` are the authoritative sources for dependency versions and compatible runtimes.

## System Architecture

DineFlow currently follows a client-server architecture with a single layered Spring Boot backend and a shared relational database. It is not a microservices architecture.

The backend exposes REST APIs independently of the frontend. During backend development, Postman was used as the client. The React application will consume those same APIs as frontend integration progresses.

```mermaid
flowchart TD
    Owner[Restaurant owner]
    Customer[Customer / table QR]
    UI[React + Vite frontend - in development]
    Postman[Postman API client]
    Owner -.-> UI
    Customer -.-> UI
    UI -.->|REST / JSON| API
    Postman -->|REST / JSON| API
    subgraph Backend[Spring Boot backend]
        API[Spring Security / HTTP entry point]
        Controller[Controllers]
        Service[Service layer / business rules]
        Repository[Spring Data JPA repositories]
        API --> Controller
        Controller --> Service
        Service --> Repository
    end
    Repository -->|Hibernate / JDBC| DB[(MySQL)]
```

Dashed connections represent frontend integration that is still under development.

### Backend Layered Architecture

| Layer | Responsibility |
| --- | --- |
| Controller | Accept HTTP requests and return API responses. |
| DTO | Define request and response contracts; validate inputs and control exposed fields. |
| Service | Implement business rules, ownership checks, order processing, and billing. |
| Repository | Perform database operations using Spring Data JPA. |
| Entity | Represent persistent domain objects and their relationships. |
| Security | Authenticate requests, validate JWTs, and populate the security context. |

A typical request travels through the security filter chain, controller, service, and repository. The service maps the relevant data into a response DTO before returning it to the client.

### Architectural Decisions

- **Layered monolith:** keep deployment and cross-module coordination simple while separating responsibilities in code.
- **API-first development:** establish and test backend contracts before integrating the user interface.
- **Relational persistence:** use MySQL for the interconnected restaurant, table, session, order, and payment domain.
- **Stateless owner authentication:** use signed JWTs rather than server-side login sessions. Dining sessions are business records, not authentication sessions.
- **Restaurant-scoped authorization:** derive the authenticated restaurant from the security context and validate resource ownership in service logic.
- **Explicit DTOs:** separate API contracts from persistence entities, including customer-facing menu responses.
- **Historical price snapshots:** retain the unit price at ordering time rather than recalculating past orders using the current menu price.
- **Configurable QR destination:** keep the destination URL in application configuration so that it can change between environments.

## Core Workflows

### 1. Restaurant Onboarding and Management

```mermaid
flowchart LR
    A[Register restaurant] --> B[Log in]
    B --> C[Receive JWT]
    C --> D[Authenticated management APIs]
    D --> E[Configure categories and menu]
    D --> F[Configure tables and QR codes]
    D --> G[Manage orders and view analytics]
```

During registration, the backend checks for duplicate email addresses, encodes the password, and persists the restaurant account. During login, Spring Security authenticates the credentials and the backend returns a JWT along with the restaurant identity.

Protected requests carry the token in the `Authorization` header. The service layer checks that requested resources belong to the authenticated restaurant.

### 2. QR-Based Ordering and Dining Sessions

```mermaid
flowchart TD
    A[Scan table QR code] --> B[Identify restaurant and table]
    B --> C{Active dining session exists?}
    C -->|Yes| D[Reuse active session]
    C -->|No| E[Create active session]
    D --> F[Browse public menu]
    E --> F
    F --> G[Select menu items and quantities]
    G --> H[Submit order]
    H --> I[Validate session, item availability and restaurant ownership]
    I --> J[Save order and item price snapshots]
    J --> K[Order status: PLACED]
```

A dining session represents a visit at a restaurant table and can contain multiple orders. The application attempts to reuse the existing active session instead of creating another on repeated scans. Once a session closes, a new visit can begin with a new session.

On order creation, the backend validates the session and menu items, captures the current unit prices, and calculates totals on the server. It does not rely on prices supplied by the customer.

### 3. Order Fulfillment

Orders follow controlled status transitions rather than arbitrary status updates.

```mermaid
stateDiagram-v2
    [*] --> PLACED
    PLACED --> CONFIRMED
    CONFIRMED --> PREPARING
    PREPARING --> READY
    READY --> SERVED
    PLACED --> CANCELLED
    CONFIRMED --> CANCELLED
    PREPARING --> CANCELLED
    SERVED --> [*]
    CANCELLED --> [*]
```

Restaurant owners can retrieve their orders, filter by status, view active orders, retrieve today's orders, and access individual order details. Status updates require authentication, resource ownership, and a valid state transition.

### 4. Billing, Payments, and Session Closure

```mermaid
flowchart TD
    A[Active dining session] --> B[Retrieve bill]
    B --> C[Initiate payment]
    C --> D[Backend calculates payable amount]
    D --> E[Simulated successful payment]
    E --> F[Record payment]
    F --> G[Close dining session]
```

The billing service determines the payable amount from session orders. Payment processing records a simulated successful payment and triggers internal session closure. Owners can also manually close their own sessions after authorization checks; customers cannot directly invoke manual closure.

**Payment limitation:** this workflow does not transfer real money. A live gateway, verified payment callbacks, and payment idempotency controls are required before accepting real payments.

### 5. Owner Dashboard and Revenue

The backend provides dashboard metrics to support restaurant operations, including:

- Today's revenue and current month's revenue, based on successful payments and payment timestamps.
- Average daily revenue for the current month, calculated as month-to-date revenue divided by the current calendar day of the month.
- Owner-scoped order retrieval and status-based operational views.

The average includes days elapsed without revenue, rather than averaging only days on which sales occurred. The visual dashboard will be implemented in React.

## Data Model

The conceptual domain model separates the restaurant's menu catalog from the ordering lifecycle. A `DiningSession` connects a physical table visit to its orders, and `OrderItem` connects an order to the selected menu item while preserving the purchase-time price.

```mermaid
erDiagram
    RESTAURANT ||--o{ CATEGORY : manages
    CATEGORY ||--o{ MENU_ITEM : contains
    RESTAURANT ||--o{ RESTAURANT_TABLE : owns
    RESTAURANT_TABLE ||--o{ DINING_SESSION : hosts
    DINING_SESSION ||--o{ ORDER : groups
    ORDER ||--o{ ORDER_ITEM : contains
    MENU_ITEM ||--o{ ORDER_ITEM : references
```

The diagram describes the confirmed core entity relationships, not the physical SQL schema. The billing and payment modules also operate on dining sessions; their exact persistence mappings should be taken from the current entity classes.

| Domain object | Responsibility |
| --- | --- |
| `Restaurant` | Restaurant identity, account credentials, and profile |
| `Category` | Restaurant-specific menu grouping |
| `MenuItem` | Item details, price, food type, category, and availability |
| `RestaurantTable` | Physical table and table-specific QR entry point |
| `DiningSession` | Active or closed table visit |
| `Order` | Session-specific order, status, and ordering timestamp |
| `OrderItem` | Menu item reference, quantity, and captured unit price |
| Billing service | Session-level payable amount calculation |
| Payment record | Payment information and outcome associated with a dining session |

Order totals are calculated from stored price snapshots:

```text
Line total  = unitPrice × quantity
Order total = sum of line totals
```

Updating a menu item's current price therefore does not change the historical price stored on an existing order item.

## Security and Business Rules

### Authentication and Authorization

```mermaid
sequenceDiagram
    participant Client
    participant Security as JWT authentication filter
    participant JWT as JwtService
    participant Users as CustomUserDetailsService
    participant Context as SecurityContext
    participant Service as Protected service
    Client->>Security: Authorization: Bearer token
    Security->>JWT: Extract identity
    Security->>Users: Load restaurant by email
    Security->>JWT: Validate token against user
    Security->>Context: Set authenticated identity
    Security->>Service: Continue protected request
    Service->>Service: Verify resource ownership
    Service-->>Client: Authorized response
```

Key security and correctness controls implemented during backend development:

- Encoded passwords and JWT-based restaurant authentication.
- Restaurant ownership checks on management operations.
- Public menu DTOs that avoid exposing unnecessary internal account or management fields.
- Request validation through Jakarta Bean Validation and service-level business rules.
- Orders restricted to active dining sessions and available menu items belonging to the session's restaurant.
- One active session per table as an application-level business invariant.
- Session-based order lookup checks, owner-specific order detail retrieval, and controlled status transitions.
- Backend-controlled order pricing, billing calculation, and session closure.

### Security Boundaries and Current Limitations

The public ordering flow intentionally does not require restaurant-owner authentication. Matching a customer-supplied session ID to an order is a consistency check, not proof that the caller is authorized to access that session. Before public deployment, customer session access needs stronger authorization (such as short-lived opaque credentials), abuse protection, and review of all public order, billing, and payment endpoints.

Other production hardening work includes secret management, HTTPS, restricted CORS configuration, token lifecycle management, standardized API errors, transaction/concurrency safeguards for session creation and payment processing, and automated access-control tests. These are roadmap items, not verified production guarantees.

## Repository Structure

Frontend and backend are organized as separate applications in the same repository.

```text
DineFlow/
├── .github/
├── .gitignore
├── README.md
├── RestaurantManagementSystem_Bcknd/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/dineflow_backend/restaurantmanagementsystem_bcknd/
│       │   │   ├── controller/
│       │   │   ├── dto/
│       │   │   ├── entity/
│       │   │   ├── repository/
│       │   │   ├── service/
│       │   │   │   └── impl/
│       │   │   └── security/
│       │   └── resources/
│       │       └── application.properties
│       └── test/
└── RestaurantManagementSystem_Fntnd/
    └── dineflow-frontend/
        ├── .gitignore
        ├── public/
        ├── src/
        │   ├── assets/
        │   ├── App.jsx
        │   ├── App.css
        │   ├── index.css
        │   └── main.jsx
        ├── eslint.config.js
        ├── index.html
        ├── package.json
        ├── package-lock.json
        └── vite.config.js
```

This is a simplified source layout. Generated dependency folders, build outputs, IDE metadata, and incidental files are omitted. The React feature structure will evolve as the UI is implemented.

## API Overview

Local backend base URL: `http://localhost:4000`

The following is a representative API reference, not an exhaustive OpenAPI specification. Route parameters in braces are placeholders.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/restaurants/register` | Public | Register restaurant |
| `POST` | `/api/restaurants/login` | Public | Authenticate and obtain JWT |
| `POST` | `/api/public/orders` | Customer | Place an order |
| `GET` | `/api/public/orders/session/{sessionId}` | Customer | Retrieve orders for a session |
| `GET` | `/api/public/orders/{orderId}` | Customer | Retrieve order details; session identifier also required |
| `PATCH` | `/api/orders/{orderId}/status?status=CONFIRMED` | Owner | Update order status |
| `POST` | `/api/public/payments` | Customer | Initiate simulated payment |
| `GET` | `/api/public/payments/session/{sessionId}` | Customer | Retrieve session payment information |
| `GET` | `/api/dashboard` | Owner | Retrieve dashboard metrics |

Other implemented API groups include restaurant profile, categories (`/api/categories`), menu items (`/api/menu-items`), tables (`/api/tables`), QR generation, public menu, dining sessions, billing, and owner order queries. For the complete route mappings, request fields, and response contracts, refer to the backend controller and DTO classes. The exact binding of the session identifier for customer order details should also be checked there.

### Example: Restaurant Login

```http
POST /api/restaurants/login
Content-Type: application/json
```

```json
{
  "email": "owner@example.com",
  "password": "example-password"
}
```

Illustrative successful response:

```json
{
  "restaurantId": 1,
  "restaurantName": "Example Restaurant",
  "token": "<JWT>"
}
```

### Example: Place an Order

```http
POST /api/public/orders
Content-Type: application/json
```

```json
{
  "sessionId": 1,
  "items": [
    {
      "menuItemId": 10,
      "quantity": 2
    },
    {
      "menuItemId": 12,
      "quantity": 1
    }
  ]
}
```

The identifiers are examples; use a valid active session and existing available menu items from the same restaurant.

### Example: Confirm an Order

```http
PATCH /api/orders/25/status?status=CONFIRMED
Authorization: Bearer <JWT>
```

Use a valid owner token and an order belonging to that restaurant whose current status is `PLACED`.

### Example: Simulate Payment

```http
POST /api/public/payments
Content-Type: application/json
```

```json
{
  "sessionId": 1
}
```

This endpoint is for the development payment flow only.

## Getting Started

### Prerequisites

- Git
- JDK compatible with the backend `pom.xml` (Java 21 used during development)
- Maven, or the Maven Wrapper if included in the checkout
- MySQL Server (8.x used during development)
- Node.js and npm compatible with the installed Vite version
- Postman or another HTTP client (optional, for API testing)

Run the following commands from the cloned repository root. Clone the repository using its actual GitHub URL if you do not already have a checkout.

### 1. Create the Database

Start MySQL and execute:

```sql
CREATE DATABASE IF NOT EXISTS dineflowdb;
```

Use a local MySQL user with appropriate permissions on this database.

### 2. Configure the Backend

Navigate to the backend directory:

```bash
cd RestaurantManagementSystem_Bcknd
```

Review `src/main/resources/application.properties`. The following is a safe configuration example using environment-variable placeholders. Apply it to your local configuration if the current file still contains literal credentials; retain any other project-specific properties already present.

```properties
server.port=4000

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/dineflowdb}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update

jwt.secret=${JWT_SECRET}
jwt.expiration=86400000
```

Set `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` in the environment before starting the application. Use a strong signing secret in the format and length expected by `JwtService`. Configure the QR destination using the existing property in the QR service; it must point to the appropriate customer-facing URL.

Example for Windows PowerShell, using local placeholders:

```powershell
$env:DB_USERNAME = "your_local_mysql_user"
$env:DB_PASSWORD = "your_local_mysql_password"
$env:JWT_SECRET = "your_compatible_signing_secret"
```

Do not commit actual credentials, JWTs, or secrets. Hibernate's `ddl-auto=update` is a development convenience; production schema changes should use version-controlled database migrations.

### 3. Run the Backend

With Maven:

```bash
mvn spring-boot:run
```

Alternatively, if the Maven Wrapper is present, use `./mvnw spring-boot:run` on macOS/Linux or `.\mvnw.cmd spring-boot:run` in Windows PowerShell.

The backend is configured to run at `http://localhost:4000`. Verify startup and database connectivity in the application logs. Test the registration/login APIs to confirm the backend is responding.

### 4. Run the Frontend

Open another terminal at the repository root:

```bash
cd RestaurantManagementSystem_Fntnd/dineflow-frontend
npm ci
npm run dev
```

Open the local URL printed by Vite, usually `http://localhost:5173`.

At the current development stage, the frontend is initialized but does not yet provide the complete restaurant or customer workflows. Frontend API configuration and allowed CORS origins must be aligned with the backend during integration.

### 5. Build the Applications

Backend (from `RestaurantManagementSystem_Bcknd`):

```bash
mvn clean package
```

Frontend (from `RestaurantManagementSystem_Fntnd/dineflow-frontend`):

```bash
npm run lint
npm run build
```

The backend Maven build generates artifacts in `target/`. Vite generates the frontend build in `dist/`. These commands are local build steps, not a production deployment procedure.

## Testing and Development Workflow

DineFlow has been developed incrementally, with each backend module implemented and manually tested before progressing to dependent modules.

```text
Define requirements → Design entities and contracts → Implement layers
    → Run application → Test REST APIs → Inspect persisted data → Refine
```

The development history progressed from project and database setup to authentication, restaurant management, menu and table management, QR/public menu, dining sessions, ordering, billing/payments, and owner analytics/order management. Frontend integration is the current milestone.

Manual verification through Postman has covered the core workflows, including registration/login, protected management operations, QR and public menu retrieval, session handling, order creation and status changes, billing, simulated payments, dashboard metrics, and owner order queries.

Run the backend's available Maven tests and the frontend linter from their respective directories:

```bash
mvn test
```

```bash
npm run lint
```

These commands do not imply comprehensive automated coverage. Planned quality work includes unit tests for service rules, integration tests against the database, cross-restaurant authorization tests, concurrency/payment failure tests, and frontend component and end-to-end tests.

## Roadmap

### Current Milestone — Frontend Integration

- [x] Core backend domain and REST APIs
- [x] Restaurant-owner authentication and management modules
- [x] QR ordering, dining sessions, and order fulfillment
- [x] Billing and simulated payment flow
- [x] Owner analytics and order queries
- [x] React + Vite + ESLint initialization
- [ ] Restaurant login, registration, navigation, and protected views
- [ ] Owner dashboard, category/menu management, table/QR management, and order management UI
- [ ] Customer QR menu, cart, ordering, order status, billing, and payment UI
- [ ] Loading, empty, and error states; responsive and accessible interfaces
- [ ] End-to-end frontend/backend integration

### Production Engineering

- [ ] Consistent API error contracts and API documentation (OpenAPI)
- [ ] Stronger customer session authorization, secret management, and environment-specific configuration
- [ ] Database migrations, transaction/concurrency review, and payment idempotency
- [ ] Automated backend, frontend, and integration tests
- [ ] Real payment gateway with server-verified payment events
- [ ] Docker-based reproducible development and application packaging
- [ ] CI/CD pipeline with automated builds, tests, and deployment gates
- [ ] Cloud hosting, managed persistence, HTTPS, and deployment configuration
- [ ] Structured logging, metrics, health checks, monitoring, and alerting
- [ ] Database backups, recovery procedures, and operational documentation
- [ ] Evaluate caching, additional data stores, messaging, and horizontal scaling based on measured requirements

The initial architecture deliberately excludes multi-customer account/session coordination, staff-role administration, inventory, and reservations. These are outside the current scope. Additional infrastructure and features will be considered only when they address a defined need.

## Contributing

For development changes:

1. Create a focused branch from the current main development branch.
2. Keep changes scoped to a feature, fix, or engineering improvement.
3. Update API contracts or documentation when behavior changes.
4. Run the relevant build, lint, tests, and manual verification before submitting changes.
5. Use descriptive commits and open a pull request for review.

Do not commit `node_modules/`, `target/`, `dist/`, local IDE metadata, private environment files, database credentials, JWT signing secrets, or real payment credentials. Keep `package-lock.json` and dependency/build configuration under version control. Root and application-specific `.gitignore` files can coexist.

For bug reports, include reproduction steps, expected and actual behavior, and relevant sanitized logs. Never include secrets or customer data in issue reports.

---

**DineFlow — Digitizing restaurant operations, one table at a time.**
