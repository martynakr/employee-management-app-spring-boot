# Employee Management App

[![Backend CI](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/backend.yml/badge.svg)](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/backend.yml)
[![Frontend CI](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/frontend.yml/badge.svg)](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/frontend.yml)

A Spring Boot REST API for managing employees and their employment contracts, with a React frontend.

- Create and list employees (each new employee gets a generated work email, e.g. `ada.lovelace@company.com`)
- Add contracts to an employee (permanent or fixed-term, full-time or part-time)
- Contracts for the same employee can't overlap

**Tech:** Java 25, Spring Boot 4, Spring Data JPA, MySQL, Flyway, springdoc (Swagger) · React, TypeScript, Vite, Tailwind, React Query

## ERD

```mermaid
erDiagram
    EMPLOYEES ||--o{ CONTRACTS : has

    EMPLOYEES {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar personal_email UK
        varchar work_email UK
        timestamp created_at
        timestamp updated_at
    }

    CONTRACTS {
        bigint id PK
        bigint employee_id FK
        date start_date
        date end_date "null = ongoing"
        varchar contract_type "PERMANENT | CONTRACT"
        varchar employment_basis "FULL_TIME | PART_TIME"
        int hours_per_week
        decimal salary
        timestamp created_at
        timestamp updated_at
    }
```

One employee can have many contracts, and each contract belongs to one employee.

## Running instructions

### Prerequisites

- Java 25
- MySQL running locally
- Node.js 24 (for the frontend)
- Docker (only for running the tests)

### Backend

1. Create a `.env` file in the project root:

   ```
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=employee_creator
   DB_USER=root
   ```

   The database is created automatically if it doesn't exist.

2. Start the API:

   ```
   ./mvnw spring-boot:run
   ```

   It runs on http://localhost:8080. The `dev` profile is active by default and seeds 20 fake employees into an empty database.

### Frontend

```
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open http://localhost:5173. Requests to `/api` are proxied to the backend on port 8080, so start the backend first.

### Migrations

The schema is managed by Flyway. Migrations live in `src/main/resources/db/migration` and run automatically when the app starts.

To change the schema, add a new file with the next version number, e.g. `V2__add_department.sql`. Don't edit a migration that has already run.

### Tests

```
./mvnw test
```

The tests use REST Assured against a real MySQL database started in Docker by Testcontainers, so Docker must be running.

## API documentation

With the backend running:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI spec (JSON):** http://localhost:8080/v3/api-docs

### Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/employees?search=ada&page=0&size=10&sort=firstName,desc` | List employees (paginated), optionally searching by first or last name; sorted by first then last name ascending unless `sort` is given |
| `GET` | `/employees/{id}` | Get one employee with their contracts |
| `POST` | `/employees` | Create an employee |
| `POST` | `/employees/{id}/contracts` | Add a contract to an employee |

## Next steps

### Dashboard

A dashboard page with an overview of the workforce:

- Contracts expiring soon (e.g. in the next 30 days), so they can be renewed in time
- Headcount, with a split of permanent vs contract and full-time vs part-time
- Employees without an active contract
- Recently hired employees

### Authentication and roles

Add login (e.g. with Spring Security and JWT) with two roles:

- **Admin:** can view, create and edit all employees and contracts
- **Employee:** can only view their own details and contracts

### Contract documents and e-signing

When a contract is created:

1. Generate a contract PDF from a template
2. Store it in S3
3. Send it to the employee to sign using an e-signature API (e.g. DocuSign, Dropbox Sign or signNow)
4. When the signature provider reports the contract as signed, store the signed PDF in S3 and mark the contract as signed

### Other improvements

- Search employees by email, and by full name (e.g. "Ada Lovelace")
- A contracts page listing all contracts, with filters (type, basis, active/ended)
- Edit and end contracts, and update or archive employees
- Deploy the app and run the tests in CI (e.g. GitHub Actions)
