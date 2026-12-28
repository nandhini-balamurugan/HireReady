# HireReady Database ER Diagram

```mermaid
erDiagram
    users ||--o| student_profiles : "has"
    users ||--o| recruiter_profiles : "has"
    users ||--o{ notifications : "receives"

    student_profiles ||--o{ resumes : "uploads"
    resumes ||--o{ extracted_skills : "contains"
    skills ||--o{ extracted_skills : "normalizes"

    recruiter_profiles ||--o{ jobs : "posts"
    jobs ||--o{ job_requirements : "defines"
    skills ||--o{ job_requirements : "standardizes"

    student_profiles ||--o{ applications : "submits"
    jobs ||--o{ applications : "receives"
    resumes ||--o{ applications : "attached_to"

    student_profiles ||--o{ interview_results : "records"
    interview_questions ||--o{ interview_results : "evaluated_in"
    student_profiles ||--o{ skill_recommendations : "receives"
    jobs ||--o{ skill_recommendations : "triggered_by"
    skills ||--o{ skill_recommendations : "recommends"
```

## Notes
- `skills` is a master taxonomy catalog enabling synonym matching (`React` ↔ `React.js`) and family-level partial credit (`SQL` ↔ `MySQL`).
- `resumes` keeps display-only parsed sections in native MySQL 8.0 `JSON` columns while `extracted_skills` is fully normalized for SQL filtering and scoring.
- `student_profiles.graduation_year` uses `INT` instead of MySQL `YEAR` for seamless cross-driver JPA/Hibernate compatibility.
