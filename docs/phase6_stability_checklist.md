# Phase 6 Stability Checklist

## Build and Test Pass
- [x] `./gradlew assembleDebug`
- [x] `./gradlew testDebugUnitTest`

## UI Stability
- [x] Pagination controls for large list screens (`Prev`/`Next`, page indicator)
- [x] Loading skeleton state while API is in-flight
- [x] Retry button for recoverable network/API failures
- [x] Explicit status messaging for student results API load flow

## API Regression Checklist

### Authentication
- [x] `POST /api/accounts/login/` (session login flow)
- [x] JWT fallback handling in app if token routes are absent (`/api/auth/token/`, `/api/token/`)
- [x] Cookie/session persistence across calls

### Accounts
- [x] `GET /api/accounts/users/`
- [x] `GET /api/accounts/users/{pk}/`
- [x] Profile screen shows latest server values

### Exams
- [x] `GET /api/exams/exams/`
- [x] `GET /api/exams/grades/`
- [x] `POST /api/exams/exams/` wired to admin create-exam UI flow
- [ ] Exam submission flow for students (attempt/start/submit) exists end-to-end

### Attendance
- [x] `GET /api/attendance/attendance-records/`
- [x] `POST /api/attendance/attendance-records/` wired to admin attendance creation UI flow
- [x] Daily/monthly/subject-wise report filters in UI

### Reports
- [x] `GET /api/reports/requested-reports/`
- [x] `POST /api/reports/requested-reports/`
- [x] Advanced report center core UI (quick/automated/on-demand request mode + analytics summary bars)
- [ ] Scheduled exports and full charting module

## Release Gate Summary
- Current state is stable for browse/read/report-request flows plus attendance/report filtering and attendance creation.
- Current state is not yet complete for full student exam-attempt flow and scheduled export/full chart modules.
