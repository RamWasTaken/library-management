# Library Management System - REST API

Spring Boot 3.x / Java 21 REST API for book, member, and loan management,
with JWT role-based auth and fine/due-date logic.

## Prerequisites

- JDK 21
- Maven 3.9+
- PostgreSQL running locally (or reachable)

## 1. Create the database

```bash
psql -U postgres -c "CREATE DATABASE library_db;"
```

Tables are created/updated automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

## 2. Environment variables

`application.properties` contains no real credentials, hostnames, or
secrets — every sensitive or environment-specific value is read from an
environment variable at startup. `DB_USERNAME`, `DB_PASSWORD`, and
`JWT_SECRET` have **no defaults**: the application will fail to start
until they're set, rather than silently running with a guessable value.

| Variable | Required | Default | Notes |
|---|---|---|---|
| `DB_HOST` | no | `localhost` | |
| `DB_PORT` | no | `5432` | |
| `DB_NAME` | no | `library_db` | |
| `DB_USERNAME` | **yes** | — | |
| `DB_PASSWORD` | **yes** | — | |
| `JWT_SECRET` | **yes** | — | HMAC signing key; must be ≥ 32 characters |
| `JWT_EXPIRATION_MS` | no | `86400000` (24h) | |
| `LOAN_PERIOD_DAYS` | no | `14` | days until a loan is due |
| `FINE_RATE_PER_DAY` | no | `10` | currency units per overdue day |
| `FINE_UNPAID_THRESHOLD` | no | `500` | unpaid fines at/above this block new loans |

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=your_local_password
export JWT_SECRET=$(openssl rand -base64 48)
```

For local development, copy `.env.example` to `.env` (or export the
variables in your shell) and never commit real values — `.env` is
already covered by `.gitignore`.

## 3. Run it

```bash
cd library-management-system
mvn spring-boot:run
```
or build a jar:
```bash
mvn clean package
java -jar target/lms-1.0.0.jar
```

API is available at `http://localhost:8080`.

## 4. Creating an admin account

The public `/api/auth/register` endpoint only ever creates `MEMBER`
accounts (deliberate — see design notes below). To create an admin,
register normally, then promote the row directly:

```sql
UPDATE members SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

## 5. Example requests

**Register**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane@example.com","password":"secret123"}'
```

**Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"secret123"}'
```
Response includes `token` — use it as `Authorization: Bearer <token>` below.

**Create a book (admin only)**
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert C. Martin","isbn":"9780132350884","genre":"Software","totalCopies":3}'
```

**List / search books (paginated)**
```bash
curl "http://localhost:8080/api/books?search=clean&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

**Issue a loan (member)**
```bash
curl -X POST "http://localhost:8080/api/loans/issue?bookId=1" \
  -H "Authorization: Bearer $MEMBER_TOKEN"
```

**Return a loan (member)**
```bash
curl -X POST http://localhost:8080/api/loans/5/return \
  -H "Authorization: Bearer $MEMBER_TOKEN"
```

**My loan history (member)**
```bash
curl http://localhost:8080/api/loans/my-loans \
  -H "Authorization: Bearer $MEMBER_TOKEN"
```

**All loans (admin)**
```bash
curl http://localhost:8080/api/loans \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## Design notes / known limitations

- **Fine payments**: fines are tracked (`fineAmount`, `finePaid`) but there's
  currently no endpoint to mark one as paid. `finePaid` defaults to `false`
  and would need to be cleared administratively until that endpoint exists.
- **Loan list pagination**: `/api/loans` and `/api/loans/my-loans` return
  full lists rather than paged results. Fine for a typical library's loan
  volume; would need pagination at larger scale.
- **Admin provisioning**: there's no API endpoint to promote a member to
  `ADMIN`. This is intentional — it's done via a direct database update to
  keep privilege escalation out of the public API surface entirely.
