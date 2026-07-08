# Training Tracker — Backend

Spring Boot 3 + MongoDB backend for tracking the org's training catalog, employee
enrollments, Hot/Cold post-training assessments, project & sprint management, and timesheets.

## Stack
- Java 21, Spring Boot 3.3
- Spring Data MongoDB
- Jakarta Bean Validation
- Maven

## Prerequisites
- JDK 21
- MongoDB running locally on `mongodb://localhost:27017` (or set the `MONGO_URI` env var)
  - Easiest: `docker run -d -p 27017:27017 --name training-mongo mongo:7`

## Run
```bash
mvn spring-boot:run
```
Server starts on `http://localhost:8080`.

CORS is pre-configured to allow requests from `http://localhost:5173` and `http://localhost:3000` (React dev servers).

On first run, `DataSeeder` automatically loads — only if the `trainings` collection is empty, so it won't re-seed on every restart:
- The training catalog (28 trainings, categorized Technical / Soft Skills / Project Management)
- 9 employees across 3 teams (Airbus-IT, Airbus-CS, Thales)
- A mix of enrollments across them with varied statuses (ENROLLED, IN_PROGRESS, COMPLETED, DROPPED)
- 6 projects with multiple sprints and burndown data
- Sample timesheets for June 2026

## API Overview

| Resource | Endpoints |
|---|---|
| Trainings | `GET/POST /api/trainings`, `GET/PUT/DELETE /api/trainings/{id}` |
| Employees | `GET/POST /api/employees`, `GET /api/employees/{id}`, `GET /api/employees/by-email` |
| Enrollments | `GET/POST /api/enrollments`, `GET /api/enrollments/{id}`, `PATCH /api/enrollments/{id}/status?status=COMPLETED` |
| Hot Assessment | `GET/POST /api/assessments/hot`, `GET /api/assessments/hot/by-enrollment/{enrollmentId}` |
| Cold Assessment | `GET/POST /api/assessments/cold`, `GET /api/assessments/cold/by-enrollment/{enrollmentId}` |
| Reports | `GET /api/reports/training/{trainingId}/summary`, `GET /api/reports/employee/{employeeId}/history`, `GET /api/reports/overview` |
| Projects | `GET/POST /api/projects`, `GET/PUT/DELETE /api/projects/{id}` |
| Sprints | `GET/POST /api/sprints`, `GET/PUT/DELETE /api/sprints/{id}` |
| Timesheets | `GET/POST /api/timesheets`, `GET/PUT/DELETE /api/timesheets/{id}` |

## Data Model

- **Training**: catalog entry (heading, url, category, tags)
- **Employee**: name, email, role (EMPLOYEE / TECH_LEAD), team
- **Enrollment**: links an employee to a training, tracks status (ENROLLED → IN_PROGRESS → COMPLETED/DROPPED)
- **HotAssessment**: submitted right after training — mirrors every field in `Hot-Post-Training-Assessment.docm` (ratings 1–5 for facilities, equipment, materials, pacing, trainer skills, etc.)
- **ColdAssessment**: submitted weeks/months later — mirrors `Cold-Post-Training-Assessment.docm` (applied knowledge?, benefits gained, manager evaluation section, etc.)
- **Project**: project metadata with status tracking
- **Sprint**: agile sprint linked to a project, includes burndown entries and tasks
- **Timesheet**: employee time entries per day/week

Both assessment models are linked to an `Enrollment` via `enrollmentId`, not directly
to the employee or training — this keeps the assessment scoped to *that specific
training instance* an employee took, which matters if they retake a course later.

## Things to Harden Before Production
- Add authentication (Spring Security) — currently fully open
- Add pagination to list endpoints
- Add indexes on `enrollmentId`, `employeeId`, `trainingId` in MongoDB for query performance
