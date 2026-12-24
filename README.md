# Stock Trading Platform

A simulated stock trading backend built with Spring Boot. The current version provides user authentication, wallet management and stock market data. It is a learning project, not a live brokerage or production trading system.

## Table of contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [System architecture](#system-architecture)
- [Application flows](#application-flows)
- [API reference](#api-reference)
- [Setup and run](#setup-and-run)
- [Testing](#testing)
- [Security and limitations](#security-and-limitations)
- [Future roadmap](#future-roadmap)

## Features

| Module | Current functionality |
| --- | --- |
| Authentication | Registration, login and JWT-based access |
| Wallet | Balance, adding simulated money and transaction history |
| Market data | Stock lookup, search, cached prices and refresh |
| Caching | Thread-safe in-memory price cache and scheduled refresh |
| Persistence | PostgreSQL with Spring Data JPA and Hibernate |
| Error handling | Centralized exception handling and request validation |

**Not implemented yet:** stock buy/sell execution, portfolio management, Redis, WebSocket, Docker, Kafka and microservices.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 27 | Backend language |
| Spring Boot 4.1.2 | Application framework |
| Spring Security + JJWT | Authentication and JWT validation |
| Spring Data JPA / Hibernate | Database access and ORM |
| PostgreSQL (Neon) | Persistent relational database |
| Maven | Build and dependency management |
| IndianAPI | External stock market data |
| ConcurrentHashMap | In-process price cache |

## System architecture

The application uses a layered monolithic architecture. All modules run in one application, with responsibilities separated into layers.

```mermaid
flowchart TD
    C[Client / Postman] --> S[Spring Security / JWT filter]
    S --> A[Auth Controller]
    S --> W[Wallet Controller]
    S --> M[Market Data Controller]
    A --> B[Service Layer]
    W --> B
    M --> B
    B --> R[Repository Layer]
    R --> D[(PostgreSQL)]
    B --> K[In-memory price cache]
    B --> E[External Market API]
    T[Scheduled refresh] --> B
```

- **Controller:** Receives HTTP requests and returns responses.
- **Service:** Implements business logic and coordinates dependencies.
- **Repository:** Performs database operations through JPA.
- **Entity:** Maps persistent domain data to database tables.
- **DTO:** Defines request and response data without exposing entities directly.
- **Security:** Authenticates protected requests using JWT.
- **Exception handler:** Converts handled exceptions into HTTP error responses.

## Application flows

### 1. User registration

```mermaid
sequenceDiagram
    participant U as Client
    participant C as Auth Controller
    participant S as Auth Service
    participant D as PostgreSQL
    U->>C: POST /api/auth/register
    C->>C: Validate request
    C->>S: Register user
    S->>D: Check and persist user
    D-->>S: Saved user
    S-->>C: Registration result
    C-->>U: HTTP response
```

The registration request is validated, and the service handles user creation and password encoding before persistence. Invalid requests or duplicate data can produce an error response.

### 2. Login and JWT authentication

```mermaid
sequenceDiagram
    participant U as Client
    participant A as Authentication
    participant D as User Repository
    participant J as JWT Service
    U->>A: POST /api/auth/login
    A->>D: Load user and verify credentials
    D-->>A: User details
    A->>J: Generate token after successful authentication
    J-->>A: JWT
    A-->>U: Login response with token
```

For a protected request, the client sends the token in the `Authorization: Bearer <token>` header. The security filter validates the token and establishes the authenticated user before the request reaches the controller. Invalid or expired tokens should be rejected.

### 3. Wallet balance and adding money

```mermaid
sequenceDiagram
    participant U as Client
    participant F as JWT Filter
    participant W as Wallet Controller
    participant S as Wallet Service
    participant D as PostgreSQL
    U->>F: Protected request with JWT
    F->>W: Authenticated request
    W->>S: Wallet operation
    S->>D: Read wallet / lock for update
    S->>D: Update balance and save transaction
    D-->>S: Commit transaction
    S-->>W: Result
    W-->>U: HTTP response
```

For a balance request, the service reads the wallet. For adding simulated money, the service validates the amount, updates the wallet and records a transaction. Database locking helps prevent conflicting concurrent updates. Related writes should be performed in a single database transaction so that failures do not leave partial updates.

### 4. Wallet transaction history

1. Client sends a JWT-protected history request.
2. The authenticated user is identified.
3. The service retrieves that user's wallet transactions from the database.
4. The API returns the transaction history.

### 5. Market data and price caching

```mermaid
flowchart TD
    A[Client requests market data] --> B[Market Data Controller]
    B --> C[Market Data Service]
    C --> D{Cached price available?}
    D -->|Yes, for cached endpoint| E[Return cached price]
    D -->|External lookup endpoint| F[Call IndianAPI]
    F --> G[Return provider response]
    H[Scheduled refresh] --> I[Fetch configured stock prices]
    I --> J[Update in-memory cache]
    J --> E
```

The price endpoints can read cached data. A separate stock lookup endpoint calls the external provider. Scheduled refresh updates the configured prices approximately every 20 minutes. External requests are subject to provider limits; cached prices may be stale if refresh fails. The cache is local to each application instance and is lost on restart.

### 6. Exception handling

1. A controller or service encounters an error.
2. The global exception handler handles supported exceptions.
3. The client receives an appropriate HTTP error response.

Examples include invalid input (400), authentication failure (401), conflict (409) and upstream market data failure (502). Exact responses depend on the exception and security configuration.

## API reference

Base URL: `http://localhost:8080`

### Authentication — public

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and obtain a JWT |

### Market data — currently public

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/public/market/stock?name=Tata%20Steel` | Fetch stock data by name |
| GET | `/api/public/market/search?query=TCS` | Search stocks |
| GET | `/api/public/market/prices` | Get cached prices |
| GET | `/api/public/market/price?symbol=TCS` | Get a cached price by symbol |
| POST | `/api/public/market/refresh` | Trigger price refresh |

### Wallet — JWT required

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/wallet/balance` | Get wallet balance |
| POST | `/api/wallet/add-money` | Add simulated money |
| GET | `/api/wallet/transactions` | Get transaction history |

Use the request DTOs for the exact JSON fields. In Postman, select **Authorization → Bearer Token** and paste the token returned by login. Never share real tokens.

## Setup and run

### Prerequisites

- JDK 27
- PostgreSQL database (local or hosted)
- IndianAPI key
- Maven or the included Maven wrapper

### Configuration

Set the database URL and username for your PostgreSQL instance in the local application configuration. Supply the following environment variables:

| Variable | Purpose |
| --- | --- |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret |
| `INDIAN_API_KEY` | External market data API key |

Use a strong JWT secret compatible with the configured signing algorithm. Do not commit credentials or API keys to GitHub.

### Run locally

From the project root on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

The default local address is `http://localhost:8080`.

## Testing

Endpoint testing is pending. Suggested Postman test order:

1. Register a new user; check invalid and duplicate input.
2. Login with valid and invalid credentials.
3. Access wallet endpoints with and without a valid JWT.
4. Add simulated money and verify balance and transaction history.
5. Test market lookup, search, cached prices and refresh.
6. Check invalid symbols, upstream failures and rate limits.
7. Test concurrent wallet requests and rollback behavior.

Automated unit and integration tests are planned using JUnit, Mockito and Spring Boot testing tools.

## Security and limitations

- The market refresh endpoint is currently public; restrict access before public deployment.
- External lookup endpoints can consume the provider's API quota; add rate limiting and controlled retries.
- Protect secrets and use HTTPS in deployed environments.
- The in-memory cache is not shared between instances and does not survive restarts.
- Buy/sell execution and portfolio management are not implemented.
- This project uses simulated funds and is not intended for real-money trading.

## Future roadmap

<!-- - [ ] Complete endpoint testing -->
<!-- - [ ] Add unit and integration tests -->
- [ ] Implement buy/sell orders and portfolio management
- [ ] Improve security and external API rate limiting
- [ ] Integrate Redis for shared caching
- [ ] Add WebSocket price updates
- [ ] Containerize with Docker
- [ ] Evaluate microservices and Kafka when needed

## Repository

[Stock Trading Platform](https://github.com/TARUN11PA/trading-platform-v1)
