# MoneyTracker: Personal Finance Tracker API

A full-stack personal finance application. The **REST API** is built with Java and Spring Boot, persists data in **PostgreSQL** through **JdbcTemplate** using the **DAO pattern**, and ships with a lightweight HTML/CSS/JavaScript frontend. The whole system starts with a single `docker compose up`, with services starting in dependency order: **database → backend → frontend**.

> **Why JdbcTemplate and not JPA/Hibernate?** I wrote the SQL by hand on purpose, to understand exactly how Java talks to a relational database: parameterised queries, row mapping, generated keys, joins and aggregations. JPA is a sensible next step once those fundamentals are solid.

---

## Table of contents

1. [What it does](#what-it-does)
2. [Tech stack](#tech-stack)
3. [Architecture](#architecture)
4. [Database design](#database-design)
5. [API reference](#api-reference)
6. [Getting started](#getting-started)
7. [Testing](#testing)
8. [Project structure](#project-structure)
9. [Design decisions](#design-decisions)
10. [Roadmap](#roadmap)
11. [Author](#author)

---

## What it does

MoneyTracker lets a user record where their money goes.

- Create, read, update and delete **categories** (Food, Transport, Salary, ...)
- Create, read, update and delete **transactions** (income or expense) linked to a category
- **Filter** transactions by type, category and date range
- Get a **monthly summary**: total income, total expenses and net balance
- Validated input with consistent, readable **error responses**
- A simple **web interface** to use all of the above
- One-command **Docker** setup with health-checked start-up ordering

Authentication is intentionally out of scope for this version, so the focus stays on API design, data access and testing. See the [roadmap](#roadmap).

---

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2 (Spring Web, Spring JDBC, Bean Validation) |
| Data access | `JdbcTemplate`, DAO pattern, `RowMapper` |
| Database | PostgreSQL 16 |
| JSON | Jackson (JSON ⇄ DTO conversion, `java.time` support) |
| Build | Maven |
| Testing | JUnit 5, Spring Boot Test, H2 in-memory database |
| Containers | Docker, Docker Compose, multi-stage builds |
| Frontend | HTML, CSS, vanilla JavaScript served by nginx |
| Tools | Postman (API testing), DBeaver (database inspection), Git |

---

## Architecture

```
| Layer | Responsibility |
|---|---|
| **Controller** | Receives HTTP requests, validates input (`@Valid`), returns status codes and JSON. Contains no SQL and no business rules |
| **Service** | Business rules (for example: the category must exist before a transaction is saved) and orchestration |
| **DAO** | The only layer that touches the database. Defined as an interface with a JDBC implementation, so the service never depends on JDBC directly |
| **RowMapper** | Converts one database row into a model object |
| **DTO Mapper** | Converts between request/response DTOs and internal models, so the API shape is independent of the table shape |
| **Exception handler** | One `@RestControllerAdvice` turns exceptions into consistent JSON errors |

### Start-up order (Docker Compose)

```
db (PostgreSQL)  ──healthy──▶  backend (Spring Boot)  ──healthy──▶  frontend (nginx)
```

Each service defines a `healthcheck`, and `depends_on` uses `condition: service_healthy`. The backend never starts before the database accepts connections, and the frontend never starts before the API is up.

---

## Database design


- **Money is stored as `NUMERIC(12,2)` and handled as `BigDecimal`**, never as `float` or `double`, to avoid rounding errors.
- Database-level constraints back up the API validation: `CHECK (amount > 0)`, `CHECK (type IN ('INCOME','EXPENSE'))`, `UNIQUE` category names and a `FOREIGN KEY` from transactions to categories.
- The schema is created by `schema.sql` on start-up (`CREATE TABLE IF NOT EXISTS`, so it is safe to re-run).

---

## API reference

Base URL: `http://localhost:8080/api` (or `http://localhost:3000/api` through the nginx proxy)

### Categories

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `GET` | `/categories` | List all categories | `200` |
| `GET` | `/categories/{id}` | Get one category | `200` |
| `POST` | `/categories` | Create a category | `201` |
| `PUT` | `/categories/{id}` | Rename a category | `200` |
| `DELETE` | `/categories/{id}` | Delete a category | `204` |

### Transactions

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `GET` | `/transactions` | List transactions (optional filters below) | `200` |
| `GET` | `/transactions/{id}` | Get one transaction | `200` |
| `POST` | `/transactions` | Create a transaction | `201` |
| `PUT` | `/transactions/{id}` | Update a transaction | `200` |
| `DELETE` | `/transactions/{id}` | Delete a transaction | `204` |

**Filters for `GET /transactions`** (all optional, combinable):

| Parameter | Example | Meaning |
|---|---|---|
| `type` | `EXPENSE` | `INCOME` or `EXPENSE` |
| `categoryId` | `1` | Only this category |
| `from` | `2026-11-01` | Date on or after |
| `to` | `2026-11-30` | Date on or before |

### Summary

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `GET` | `/summary?year=2026&month=11` | Income, expenses and balance for a month | `200` |

### Example requests and responses

**Create a category**

```http
POST /api/categories
Content-Type: application/json

{ "name": "Food" }
```
```json
{ "id": 1, "name": "Food" }
```

**Create a transaction**

```http
POST /api/transactions
Content-Type: application/json

{
  "description": "Groceries",
  "amount": 650.00,
  "type": "EXPENSE",
  "date": "2026-11-28",
  "categoryId": 1
}
```
```json
{
  "id": 1,
  "description": "Groceries",
  "amount": 650.00,
  "type": "EXPENSE",
  "date": "2026-11-28",
  "categoryName": "Food"
}
```

**Monthly summary**

```http
GET /api/summary?year=2026&month=11
```
```json
{
  "totalIncome": 18500.00,
  "totalExpenses": 2749.00,
  "netBalance": 15751.00
}
```

### Validation rules

| Field | Rule |
|---|---|
| `description` | Required, not blank, max 255 characters |
| `amount` | Required, must be greater than zero |
| `type` | Required, `INCOME` or `EXPENSE` |
| `date` | Required, ISO format `yyyy-MM-dd` |
| `categoryId` | Required, must reference an existing category |
| category `name` | Required, not blank, max 100 characters, unique |

### Error format

Every error uses the same JSON shape:

```json
{
  "timestamp": "2026-12-04T08:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Category 999 not found"
}
```

| Status | When |
|---|---|
| `400 Bad Request` | Validation failed or the request body is malformed |
| `404 Not Found` | The requested category or transaction does not exist |
| `409 Conflict` | Duplicate category name, or deleting a category that still has transactions |

---

## Getting started

### Option A: Docker (recommended)

**Prerequisites:** Docker Desktop (on Windows, use the WSL 2 backend).

```bash
git clone <your-repo-url>
cd <repo-folder>

# 1. Create your environment file from the template
cp .env.example .env        # Windows PowerShell: Copy-Item .env.example .env

# 2. Build and start everything (db -> backend -> frontend)
docker compose up --build
```

| Service | URL |
|---|---|
| Frontend | http://localhost:3000 |
| API | http://localhost:8080/api/categories |
| PostgreSQL (for DBeaver) | `localhost:5433` |

Stop with `docker compose down` (data is kept in a Docker volume). Use `docker compose down -v` to also delete the data.

### Option B: Run locally

1. Install PostgreSQL and create a database called `MoneyTracker_db`.
2. Set the connection details in `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/MoneyTracker_db
   spring.datasource.username=<your-user>
   spring.datasource.password=<your-password>
   spring.sql.init.mode=always
   ```
3. Run the backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

### Verify it works

```bash
# Containers healthy?
docker compose ps

# Database tables exist?
docker compose exec db psql -U MoneyTracker -d MoneyTracker_db -c "\dt"

# API responds? (expect [] on a fresh database)
curl http://localhost:8080/api/categories
```

On Windows PowerShell use `curl.exe` instead of `curl`, or `Invoke-RestMethod`.

---

## Testing

The backend has an automated test suite. **All 36 tests pass.**

![Maven test run: 36 tests, 0 failures, 0 errors, BUILD SUCCESS](docs/images/test-results.png)

*Maven test run on 4 December 2026: `Tests run: 36, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` in 21.5 seconds.*

| Result | Count |
|---|---|
| Tests run | 36 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

### Test classes

| Test class | Package | Tests | Result |
|---|---|---|---|
| `TransactionRepositoryIntegrationTests` | `com.MoneyTracker.demo.repositories` | 4 | Passed |
| All other test classes | `com.MoneyTracker.demo` | 32 | Passed |

Repository integration tests run against an **in-memory H2 database** (`jdbc:h2:mem:testdb`) with a real Spring context and a real Hikari connection pool. They need no external services, so they run anywhere, including CI.

### Run the tests

```bash
cd backend
mvn test
```

Per-class reports are written to `backend/target/surefire-reports/`.

---

## Project structure

```
MoneyTracker-app/
├── docker-compose.yml          # db -> backend -> frontend, with health checks
├── .env.example                # environment variable template
├── backend/
│   ├── Dockerfile              # multi-stage build (Maven build, slim JRE runtime)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/MoneyTracker/demo/
│       │   ├── controllers/    # REST endpoints
│       │   ├── services/       # business rules
│       │   ├── repositories/   # DAO interfaces + JdbcTemplate implementations
│       │   ├── mappers/        # RowMappers and DTO mappers
│       │   ├── models/         # Category, Transaction, TransactionType
│       │   ├── dto/            # request/response objects (JSON shapes)
│       │   └── exceptions/     # custom exceptions + global handler
│       ├── main/resources/     # application.properties, schema.sql
│       └── test/               # integration and unit tests
├── frontend/
│   ├── Dockerfile              # nginx image
│   ├── nginx.conf              # serves static files, proxies /api to the backend
│   ├── index.html
│   ├── style.css
│   └── app.js
└── docs/images/                # screenshots used in this README
```

---

## Design decisions

| Decision | Reason |
|---|---|
| **DAO behind an interface** | The service layer depends on an abstraction, so the persistence technology can change without touching business logic, and the DAO can be mocked in tests |
| **Parameterised SQL (`?` placeholders) everywhere** | Prevents SQL injection, including in the dynamically built filter query, where only the *structure* is assembled and all *values* stay as parameters |
| **DTOs separate from models** | Clients can only send and receive the fields the API intends to expose, and database changes do not automatically change the API |
| **`BigDecimal` and `NUMERIC` for money** | Exact decimal arithmetic, no floating-point rounding errors |
| **Validation at two levels** | Bean Validation gives friendly `400` responses, and database constraints are the last line of defence |
| **Aggregation in SQL** | Monthly totals use `SUM ... GROUP BY` in the database instead of loading every row into Java |
| **Centralised exception handling** | One `@RestControllerAdvice`, so every failure returns the same JSON shape and never leaks a stack trace |
| **nginx reverse proxy in front of the API** | The browser only talks to one origin, so no CORS configuration is needed |
| **Health-checked start-up order** | `depends_on: condition: service_healthy` avoids the classic "app starts before the database is ready" crash |
| **Multi-stage Docker build** | The final image contains only the JRE and the jar, which makes it smaller and faster to ship |
| **Credentials in `.env` (git-ignored)** | No secrets in source control, and `.env.example` documents what is needed |

---

## Author

**Thembalethu**

Built as a hands-on backend project to practise layered architecture, SQL and JDBC, REST API design, automated testing and containerisation.