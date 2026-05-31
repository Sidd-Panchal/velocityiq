# Developer Productivity Insights Platform

A production-grade, portfolio-ready full-stack SDLC diagnostics platform. This system extracts raw database event markers (issues, pull requests, builds, production defect reports) and computes key DevOps research metrics (Lead Time, Cycle Time, defect rates, releases) inside a Java Metrics and Rules Engine. It then uses OpenRouter's free AI models (with a local fallback analyzer) to supply context summaries, root causes, and risk reviews on a sleek React dashboard.

---

## ⚙️ Core Architecture & Tech Stack

### Architecture Workflow
```
[Database (PostgreSQL)] 
      ↓
[JPA Entities & Spring Data Repositories]
      ↓
[Java Metrics Engine] -> Computes Lead Time, Cycle Time, Bug Rate, and Health Index
      ↓
[Java Rules Engine] -> Evaluates SLAs, publishes & tracks Recommendations
      ↓
[OpenRouter Client] -> Enriches findings with google/gemini-2.5-flash:free (or local fallback)
      ↓
[REST Controller Endpoints] -> Exposes Secure JSON APIs
      ↓
[Vite + React + TS Dashboard] -> Smooth charts and dark mode layouts
```

### Technology Matrix
* **Backend**: Java 21, Spring Boot 3.2.5, Spring Security, JWT, Spring Data JPA, WebFlux (WebClient), PostgreSQL.
* **Frontend**: React 18, TypeScript, Tailwind CSS, Vite, Recharts, Framer Motion, Axios, React Router.
* **AI Engine**: OpenRouter API (`google/gemini-2.5-flash:free` primary, `qwen/qwen-2.5-7b-instruct:free` fallback, with an automated local rule-based fallback generator).

---

## 📂 Project Structure

```
├── backend/
│   ├── src/main/java/com/devinsights/
│   │   ├── config/          # AIConfig, SecurityConfig, DatabaseSeeder
│   │   ├── controller/      # Auth, Developer, Metrics, Team, Recommendations APIs
│   │   ├── dto/             # API request/response structures
│   │   ├── entity/          # JPA database tables (Developer, PR, Issue, etc.)
│   │   ├── exception/       # GlobalExceptionHandler
│   │   ├── metrics/         # Mathematical Metrics calculation engine
│   │   ├── rules/           # Java Recommend Engine logic
│   │   ├── security/        # JWT validation filter and providers
│   │   └── service/         # Business logic services
│   ├── src/test/java/       # JUnit 5 & Mockito test suites
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── components/      # KPICards, HealthGauges, TimelineWidgets
│   │   ├── context/         # AuthContext (JWT), ThemeContext (Dark Mode)
│   │   ├── layouts/         # Responsive Sidebar layouts
│   │   ├── pages/           # Login, Register, Developer & Manager Dashboards
│   │   ├── routes/          # ProtectedRoute wrappers & AppRoutes
│   │   ├── services/        # Axios interceptors (api.ts)
│   │   ├── types/           # TypeScript API interfaces
│   │   └── main.tsx & App.tsx
│   ├── Dockerfile
│   ├── tailwind.config.js
│   └── package.json
│
└── docker-compose.yml       # Local PostgreSQL database, Backend & Frontend containers
```

---

## 💾 Database Schema

The platform uses a PostgreSQL schema automatically managed by Hibernate:

```mermaid
erDiagram
    DEVELOPERS {
        Long id PK
        String name
        String email
        String team
        String role
        LocalDateTime createdAt
    }
    ISSUES {
        Long id PK
        String title
        String description
        Long developerId FK
        String status
        LocalDateTime createdDate
        LocalDateTime inProgressDate
        LocalDateTime completedDate
    }
    PULL_REQUESTS {
        Long id PK
        Long developerId FK
        String title
        LocalDateTime openedDate
        LocalDateTime mergedDate
    }
    DEPLOYMENTS {
        Long id PK
        LocalDateTime deploymentDate
        String status
    }
    PRODUCTION_BUGS {
        Long id PK
        Long issueId FK
        Long developerId FK
        String title
        LocalDateTime reportedDate
    }
    AI_INSIGHTS {
        Long id PK
        Long developerId FK
        String summary
        String priority
        LocalDateTime createdAt
    }
    RECOMMENDATIONS {
        Long id PK
        Long developerId FK
        String ruleName
        String description
        String impact
        String priority
        LocalDateTime createdAt
    }
    USERS {
        Long id PK
        String username
        String password
        String email
        String role
    }
```

---

## 🔌 API Endpoints Documentation

All requests except `/api/auth/**` require a bearer token header: `Authorization: Bearer <TOKEN>`

### Authentication
* **POST** `/api/auth/register`
  * Body: `{"username": "dev", "email": "dev@devinsights.com", "password": "password", "role": "DEVELOPER"}`
  * Responses: JWT token & user credentials.
* **POST** `/api/auth/login`
  * Body: `{"username": "dev", "password": "password"}`

### Developers Registry
* **GET** `/api/developers` -> List all developers.
* **GET** `/api/developers/{id}` -> Find developer profile.
* **GET** `/api/developers/team/{teamName}` -> Find devs on a specific team.

### Diagnostics & Dashboards
* **GET** `/api/metrics/{developerId}` -> Calculate and fetch live metrics.
* **GET** `/api/dashboard/{developerId}` -> Compile composite developer dashboard data.
* **GET** `/api/team/summary?teamName=Alpha Team` -> Compile manager dashboard data.
* **GET** `/api/team/health` -> Simplified team health indices.

### AI & Recommendations
* **POST** `/api/ai/analyze`
  * Body: `{"developerId": 1}` -> Triggers forced insights generation.
* **GET** `/api/recommendations/{developerId}` -> Get active recommendations.
* **PUT** `/api/recommendations/{id}/status?status=IN_PROGRESS` -> Update tracking status (`PENDING`, `IN_PROGRESS`, `RESOLVED`).

---

## 🐳 Docker Deployment Instructions

To run the entire platform locally using Docker Compose, execute these commands from the project root:

### 1. Configure OpenRouter API Key (Optional)
If you have an OpenRouter key, export it in your environment:
```cmd
set OPENROUTER_API_KEY=your_key_here
```
If not configured, the platform **automatically falls back** to the local Java analytics builder, ensuring the application remains 100% functional with realistic mock charts!

### 2. Launch Services
Run docker-compose:
```bash
docker-compose up --build
```
This builds and boots:
* **PostgreSQL Database** running on port `5432`
* **Spring Boot API Backend** running on port `8080`
* **React Nginx Web Server** running on port `80` (access via `http://localhost`)

### Seed Logins (Auto-Provisioned)
The database is auto-seeded with 4 developers and a 6-month historical log of events. Use these accounts:
* **Developer Dashboard View**: Username `dev` / Password `password`
* **Manager Dashboard View**: Username `manager` / Password `password`
* **Admin Dashboard View**: Username `admin` / Password `password`

---

## 🧪 Running Tests Locally

To validate the backend calculations and API controller routing:
```bash
cd backend
mvn test
```
The test coverage targets 80%+ covering core computation pipelines and JWT authentication endpoints.
