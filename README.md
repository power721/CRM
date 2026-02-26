# CRM System

A full-stack CRM (Customer Relationship Management) system built with **Spring Boot** (backend) and **Vue 3** (frontend).

## Features

- **Dashboard** — Overview with stats, revenue, pipeline value, charts by status/stage, recent activities
- **Customers** — CRUD with status tracking (Lead → Prospect → Customer → Inactive)
- **Contacts** — Manage contacts linked to customers
- **Deals** — Sales pipeline with stages (Qualification → Proposal → Negotiation → Won/Lost)
- **Activities** — Track calls, emails, meetings, notes, tasks with completion status

## Tech Stack

- **Backend**: Spring Boot 3.2, Spring Data JPA, H2 Database, Bean Validation
- **Frontend**: Vue 3, Vue Router, Axios, Vite

## Prerequisites

- Java 21+
- Node.js 18+
- Maven 3.8+

## Running the Application

### Backend (Spring Boot)

```bash
# From project root
./mvnw spring-boot:run
```

The API will start at `http://localhost:8080`. Sample data is auto-loaded on first run.

**API Endpoints:**
- `GET /api/dashboard` — Dashboard stats
- `GET/POST /api/customers` — List/Create customers
- `GET/PUT/DELETE /api/customers/{id}` — Get/Update/Delete customer
- `GET/POST /api/contacts` — List/Create contacts
- `GET/PUT/DELETE /api/contacts/{id}` — Get/Update/Delete contact
- `GET/POST /api/deals` — List/Create deals
- `GET/PUT/DELETE /api/deals/{id}` — Get/Update/Delete deal
- `GET/POST /api/activities` — List/Create activities
- `GET/PUT/DELETE /api/activities/{id}` — Get/Update/Delete activity

### Frontend (Vue 3)

```bash
cd frontend
npm install
npm run dev
```

The frontend will start at `http://localhost:5173`.

## Database

Uses H2 file-based database stored in `./data/crm`. Access H2 console at `http://localhost:8080/h2-console`:
- JDBC URL: `jdbc:h2:file:./data/crm`
- Username: `sa`
- Password: *(empty)*
