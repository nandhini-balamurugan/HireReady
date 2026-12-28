# HireReady REST API Documentation

Base URL: `http://localhost:8080/api/v1`  
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`  
Authentication: `Authorization: Bearer <JWT>`

All responses follow the uniform envelope:
```json
{
  "success": true,
  "message": "Descriptive message",
  "data": { },
  "timestamp": "2026-12-28T14:30:00Z"
}
```

## Public Endpoints
| Method | Path | Description |
|---|---|---|
| `GET` | `/health` | API health check |
| `GET` | `/skills` | List normalized master skills catalog |
| `GET` | `/jobs?keyword=&location=&skillId=` | Search open jobs |
| `GET` | `/jobs/{id}` | Job posting details |
| `POST` | `/auth/register/student` | Register student account (`201`) |
| `POST` | `/auth/register/recruiter` | Register recruiter account (`PENDING` approval) |
| `POST` | `/auth/login` | Obtain Bearer JWT access token |

## Authenticated Endpoints
| Method | Path | Description |
|---|---|---|
| `GET` | `/auth/me` | Current user summary |
| `GET` | `/notifications` | List notifications |
| `GET` | `/notifications/unread-count` | Unread badge count |
| `PATCH` | `/notifications/{id}/read` | Mark single notification read |
| `PATCH` | `/notifications/read-all` | Mark all notifications read |

## Student Portal (`ROLE_STUDENT`)
| Method | Path | Description |
|---|---|---|
| `GET` | `/student/dashboard` | KPIs, readiness score, pipeline summary |
| `GET` / `PUT` | `/student/profile` | View/update academic & portfolio profile |
| `POST` | `/student/resumes` | Upload PDF (multipart `file`); runs PDFBox + NLP analysis |
| `GET` | `/student/resumes` | Resume history with extracted skills & quality report |
| `GET` | `/student/resumes/{id}/download` | Download PDF |
| `GET` | `/student/matching/jobs` | All open jobs ranked by compatibility score |
| `GET` | `/student/matching/jobs/{jobId}` | Detailed breakdown + formula explanation |
| `POST` | `/student/matching/jobs/{jobId}/generate-recommendations` | Save missing skills to roadmap |
| `POST` | `/student/jobs/{jobId}/apply` | Apply using active resume |
| `GET` | `/student/applications` | Application status tracking |
| `GET` | `/student/recommendations` | Skill learning roadmap |
| `PATCH` | `/student/recommendations/{id}/status` | Update learning status |
| `GET` | `/student/interview/questions` | Filter technical/aptitude/resume questions |
| `POST` | `/student/interview/generate` | Generate questions (`LLM` or `LOCAL_TEMPLATE`) |
| `POST` | `/student/interview/attempt` | Submit MCQ answer or self-confidence score |
| `GET` | `/student/interview/history` | Attempt history |
| `GET` | `/student/interview/stats` | Accuracy & average score stats |

## Recruiter Portal (`ROLE_RECRUITER`)
| Method | Path | Description |
|---|---|---|
| `GET` | `/recruiter/dashboard` | Approval status, jobs & applicant stats |
| `GET` / `PUT` | `/recruiter/profile` | Company profile management |
| `POST` | `/recruiter/jobs` | Create job (requires `APPROVED` recruiter) |
| `PUT` | `/recruiter/jobs/{jobId}` | Update job & skill requirements |
| `PATCH` | `/recruiter/jobs/{jobId}/status` | Open/close/draft job |
| `GET` | `/recruiter/jobs` | Jobs posted by recruiter |
| `GET` | `/recruiter/jobs/{jobId}/candidates?skill=&minScore=&status=` | Ranked applicants with filters |
| `PATCH` | `/recruiter/applications/{id}/status` | Shortlist/schedule/select/reject + notify student |
| `GET` | `/recruiter/students/{studentId}/profile` | Student profile inspection |
| `GET` | `/recruiter/resumes/{resumeId}/download` | Authorized applicant PDF download |

## Administrator Portal (`ROLE_ADMIN`)
| Method | Path | Description |
|---|---|---|
| `GET` | `/admin/dashboard` | Platform KPIs, status & branch distributions |
| `GET` | `/admin/students` | List all students |
| `GET` | `/admin/recruiters?status=` | List recruiters |
| `PATCH` | `/admin/recruiters/{id}/approval` | Approve/reject recruiter + notify |
| `PATCH` | `/admin/users/{userId}/status` | Activate/deactivate account |
| `GET` | `/admin/jobs` | List all job postings |
| `PATCH` | `/admin/jobs/{jobId}/status` | Moderate job status |
| `GET` | `/admin/applications` | Monitor all applications |
| `GET` | `/admin/reports/summary` | Placement summary report |
