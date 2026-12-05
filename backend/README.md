# ThumbShield Backend — CSIT321 Increment 1
Spring Boot 3, Java 17, Spring Data JPA, MySQL and H2.

## Run with H2 (default)
Install JDK 17+ and Maven, then run `mvn spring-boot:run`.
API: `http://localhost:8080`; H2 console: `http://localhost:8080/h2-console`.
H2 JDBC URL: `jdbc:h2:mem:thumbshielddb`, username `sa`, blank password.

## Run with MySQL
Create database `thumbshield`, then set `SPRING_PROFILES_ACTIVE=mysql`, `DB_USERNAME`, and `DB_PASSWORD` before `mvn spring-boot:run`.
Default URL is `jdbc:mysql://localhost:3306/thumbshield`.

## See it on localhost
1. `mvn spring-boot:run` (needs JDK 17+ and Maven; the first run downloads dependencies).
2. Open **http://localhost:8080/** : a temporary dev console to log in, register, edit your profile and view both dashboards.
3. Demo accounts (created on an empty database; `thumbshield.seed.enabled=true` in dev):
   - learner@thumbshield.local / Learner123!
   - educator@thumbshield.local / Educator123!
   - admin@thumbshield.local / Admin123!
4. Or import `postman/ThumbShield.postman_collection.json`. The login requests store the token automatically.

## Basic features (Must-have and Should-have)
| Feature | Endpoints |
|---|---|
| Registration and login | `POST /api/auth/register` (LEARNER or EDUCATOR; an EDUCATOR also sends `teachingCourse`, the course they teach, and a course with that name is created for them; ADMIN is seeded, never self-registered), `POST /api/auth/login` |
| Logout and session handling | `POST /api/auth/logout`, `GET /api/auth/me`. Bearer token, only its SHA-256 hash is stored, 24 h expiry (`thumbshield.session.hours`), revoked on logout |
| Profile management | `GET/PUT /api/profile`, `PUT /api/profile/password` (other sessions are revoked) |
| Learner dashboard | `GET /api/dashboard/learner` (LEARNER only) |
| Educator dashboard | `GET /api/dashboard/educator` (EDUCATOR only) |

| Browse and join courses | `GET /api/dashboard/learner/courses`, `POST` / `DELETE /api/dashboard/learner/courses/{id}/enroll` |
| Upload lessons (PDF to cards + quiz) | `POST /api/dashboard/educator/upload` (EDUCATOR only; multipart: `file`, `courseId`, optional `title`). Makes a deck of micro-cards and multiple-choice questions inside that educator's own course, so learners who joined the course see it in My lesson. Text PDFs only (no scanned images), up to 10 MB / 200 pages. Logic: `tayo/pdfreviewer/ReviewerBuilder.java` (no AI) and `tayo/pdfreviewer/PdfReviewerService.java` (PDFBox) |

Send `Authorization: Bearer <token>` on every `/api/**` call except register and login.
Role rules: Admin/Learner/Educator CRUD routes are ADMIN only; writes to courses, decks, micro-cards and questions need EDUCATOR or ADMIN.
React dev servers on ports 3000 and 5173 are allowed by CORS (`thumbshield.cors.allowed-origins`).

## CRUD routes
`/api/learners`, `/api/educators`, `/api/admins`, `/api/courses`, `/api/decks`,
`/api/micro-cards`, `/api/focus-sessions`, `/api/retrieval-questions`,
`/api/interception-events`, `/api/blocked-apps`, `/api/card-progress`,
`/api/gesture-logs`, `/api/enrollments`.
Each route supports GET all, GET by ID, POST, PUT by ID, DELETE by ID.
Enrollment uses composite routes: `/api/enrollments/{learnerId}/{courseId}`.

## Design notes
- User uses JOINED inheritance with a role discriminator and Learner/Educator/Admin subtypes.
- Supporting ERD entities Enrollment, BlockedApp, CardProgress and GestureLog are included.
- Create referenced records first; request JSON can refer to existing records using nested objects with IDs (for example `"educator":{"userId":1}`).
- Passwords are hashed with BCrypt. Raw values sent to the legacy CRUD routes are hashed before saving.
- The API stores interception and question records; Android accessibility monitoring, actual app blocking, checkpoint selection/evaluation and offline sync are outside this CRUD increment.
- `ddl-auto=update` is for development only; use database migrations before production.
