# Employee Management App

[![Backend CI](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/backend.yml/badge.svg)](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/backend.yml)
[![Frontend CI](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/frontend.yml/badge.svg)](https://github.com/martynakr/employee-management-app-spring-boot/actions/workflows/frontend.yml)

A Spring Boot REST API for managing employees and their employment contracts, with a React frontend.

- Create, list and search employees (each new employee gets a generated work email, e.g. `ada.lovelace@company.com`)
- Add contracts to an employee: department, role, dates, permanent or fixed-term, full-time or part-time
- Fixed-term contracts must have an end date, and permanent contracts can't have one
- Contracts for the same employee can't overlap
- Each contract reports whether it's **active** (today is between its start and end date) and **expiring soon** (ends within 30 days)
- The employee details page lists the employee's contracts from newest to oldest, with Active and Expiring soon badges
- The contracts page lists all contracts (paginated, newest first) with the employee they belong to
- Each contract has a details page (`/contracts/{id}`) with its salary, hours, type and basis, reachable from the employee page and the contracts page
- Departments (Finance, Engineering, Sales, …) are reference data created by a migration

**Tech:** Java 25, Spring Boot 4, Spring Data JPA, MySQL, Flyway, springdoc (Swagger) · React, TypeScript, Vite, Tailwind, React Query

## ERD

```mermaid
erDiagram
    EMPLOYEES ||--o{ CONTRACTS : has
    DEPARTMENTS ||--o{ CONTRACTS : "belongs to"

    EMPLOYEES {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar personal_email UK
        varchar work_email UK
        timestamp created_at
        timestamp updated_at
    }

    DEPARTMENTS {
        bigint id PK
        varchar name UK
        timestamp created_at
        timestamp updated_at
    }

    CONTRACTS {
        bigint id PK
        bigint employee_id FK
        bigint department_id FK
        varchar role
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

One employee can have many contracts, and each contract belongs to one employee and one department. The department and role live on the contract rather than the employee, so an employee's history shows moves between departments and roles over time.

## Running instructions

### Prerequisites

- Java 25
- MySQL 8.4 running locally (the tests also use 8.4)
- Node.js 24 (for the frontend)
- Docker (only for running the tests)

### Backend

1. Copy the example env file in the project root:

   ```
   cp .env.example .env
   ```

   ```
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=employee_creator
   DB_USER=root
   DB_PASSWORD=
   spring.profiles.active=dev
   ```

   The database is created automatically if it doesn't exist. `.env` is gitignored, so keep local settings there.

2. Start the API:

   ```
   ./mvnw spring-boot:run
   ```

   It runs on http://localhost:8080. The `dev` profile (set in `.env`) seeds an empty database with 80 fake employees and a realistic contract history for each: a random department and role per contract, with some contracts ongoing, some expiring soon, some ended and some employees with none. Employees and contracts are only seeded when their table is empty, so to reseed, empty the table first.

### Production build

```
./mvnw clean package
java -jar target/employee_creator-0.0.1-SNAPSHOT.jar
```

Set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` and `DB_PASSWORD` as real environment variables on the server instead of using a `.env` file. Without the `dev` profile nothing is seeded.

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

| Migration | What it does |
|---|---|
| `V1__create_iniital_schema.sql` | Creates `employees` and `contracts` |
| `V2__create_departments_table.sql` | Creates `departments` and inserts the 10 departments |
| `V3__add_department_and_role_to_contracts.sql` | Adds the required `department_id` and `role` to contracts (existing rows get the first department and the role `Unassigned`) |

Departments are added through migrations rather than the `dev` seeder, so they exist in every environment, including production.

To change the schema, add a new file with the next version number, e.g. `V4__add_contract_notes.sql`. Don't edit a migration that has already run: Flyway will refuse to start with a checksum mismatch.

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
| `POST` | `/employees/{id}/contracts` | Add a contract to an employee (requires `departmentId` and `role`; 404 if the department doesn't exist, 409 if it overlaps another contract) |
| `GET` | `/contracts?page=0&size=10&sort=endDate,asc` | List all contracts (paginated) with their employee; newest start date first unless `sort` is given |
| `GET` | `/contracts/{id}` | Get one contract with its employee and department |
| `GET` | `/departments` | List all departments, sorted by name |

Contracts in responses include their `department` (`{ id, name }`), `role`, and the calculated `active` and `expiringSoon` flags. In `GET /employees/{id}`, contracts are ordered newest start date first.

## Next steps

### Add contract form

The employee details page has an "Add contract" button, but its page (`/employees/{id}/contracts/new`) doesn't exist yet. It needs a form (React Hook Form + Zod) that:

- Fills the department dropdown from `GET /departments`
- Posts to `POST /employees/{id}/contracts` and shows overlap (409) and validation (400) errors

### Dashboard

The dashboard page (`/`) is a placeholder. It should give an overview of the workforce:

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

- Add filters (department, type, basis, active/ended) and sorting by end date to the contracts page (`/contracts`)
- Show each employee's current role and department on the employee list
- Edit and end contracts, and update or archive employees
- Deploy the app
