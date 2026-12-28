# HireReady – AI-Powered Placement Intelligence System

HireReady is a full-stack campus placement platform connecting **Students**, **Recruiters**, and **Administrators** with automated PDF resume analysis, transparent job compatibility matching, skill-gap roadmaps, and AI-powered interview/aptitude preparation.

## Tech Stack
- **Frontend**: React 18, Vite 6, Tailwind CSS 3, Axios, React Router 7, Recharts, Lucide Icons
- **Backend**: Java 21, Spring Boot 3.4.3, Spring Data JPA, Spring Security (JWT + BCrypt), Maven, Apache PDFBox 3.0.3, SpringDoc OpenAPI
- **Database**: MySQL 8.0 (13 normalized tables) + H2 MySQL-mode for automated tests
- **AI / NLP**: PDFBox text extraction + alias-aware NLP skill matcher + pluggable Gemini / OpenAI REST provider (with deterministic local template fallback)

## Project Structure
```text
HireReady/
├── docker-compose.yml            # MySQL 8.0 with automatic schema & seed init
├── .env.example                  # Environment variable template
├── database/
│   ├── schema.sql                # Normalized 13-table MySQL 8.0 DDL
│   ├── seed.sql                  # Skills, demo accounts, jobs & curated questions
│   └── er-diagram.md
├── docs/
│   ├── API_DOCUMENTATION.md
│   └── HireReady.postman_collection.json
├── hireready-backend/            # Spring Boot 3 REST API + Dockerfile
└── hireready-frontend/           # React + Vite + Tailwind SPA + Dockerfile + nginx.conf
```

## Quick Start (Local Development)

### 1. Start MySQL 8.0
```bash
cd HireReady
cp .env.example .env
docker compose up -d
```
*(Alternatively, execute `database/schema.sql` and `database/seed.sql` in MySQL Workbench.)*

### 2. Run Spring Boot Backend
```bash
cd hireready-backend
mvn spring-boot:run
```
- API Base URL: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Optional Live LLM: set `AI_PROVIDER=GEMINI` (or `OPENAI`) and `AI_API_KEY=<your-key>` in your environment.

### 3. Run React Frontend
```bash
cd hireready-frontend
npm install
npm run dev
```
- Web App: `http://localhost:5173` (proxies `/api` → `http://localhost:8080`)

## Demo Accounts
| Role | Email | Password |
|---|---|---|
| Admin | `admin@hireready.edu` | `Admin@123` |
| Recruiter (Approved) | `recruiter@techcorp.com` | `Recruiter@123` |
| Recruiter (Pending) | `hr@cloudnova.io` | `Recruiter@123` |
| Student | `aarav.sharma@college.edu` | `Student@123` |

## Job Matching Formula
```text
Exact Match      = 1.00 * weight
Family Match     = 0.60 * weight   (e.g., SQL <-> MySQL)
Missing Skill    = 0.00 * weight
Weighted Score % = round(sum(weight_i * factor_i) / sum(weight_i) * 100)
```
Example: Student `{Java, HTML, CSS, JavaScript, React.js, SQL}` vs Job `{Java, Spring Boot, MySQL, React.js, Microservices}` → **40% exact**, **52% weighted**.

## Automated Testing
```bash
cd hireready-backend
mvn test -B
```
Covers context/JPA schema initialization, BCrypt/JWT authentication & RBAC (`401`/`403`), end-to-end student/recruiter/admin workflow, PDF magic-byte validation, exact matching formula unit test, real PDFBox resume parsing, and AI interview question generation/grading.

For manual API testing, import `docs/HireReady.postman_collection.json` into Postman.

## Production Deployment Notes
1. Generate a strong Base64 256-bit `JWT_SECRET` and set `SPRING_PROFILES_ACTIVE=prod` / `JPA_DDL_AUTO=validate`.
2. Build container images:
   ```bash
   docker build -t hireready-backend ./hireready-backend
   docker build -t hireready-frontend ./hireready-frontend
   ```
3. Mount persistent storage (or swap `LocalFileStorageService` for S3/GCS) for `/app/uploads/resumes`.
4. Set `CORS_ALLOWED_ORIGINS` to your deployed HTTPS frontend domain.
