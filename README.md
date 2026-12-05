# ThumbShield (backend + frontend)

```
ThumbShield/
├── backend/    Spring Boot API   (mvn spring-boot:run  -> http://localhost:8080)
└── frontend/   React + Vite app  (npm install, npm run dev -> http://localhost:5173)
```

Start the backend first, then the frontend. See `backend/README.md` and `frontend/README.md` for details.

## Where each feature lives

Every feature has its own folder named after the person who owns it.
Backend code is under `backend/src/main/java/com/csit321g5/thumbshield/`; frontend code is under `frontend/src/`.

### Lagahit

| Feature | Frontend (`frontend/src/Lagahit/`) | Backend (`.../thumbshield/lagahit/`) |
|---|---|---|
| Login | `Login/LoginPage.jsx` | `login/LoginController.java`, `LoginService.java`, `LoginRequest.java`, `LoginResponse.java` |
| Register | `Register/RegisterPage.jsx` | `register/RegisterController.java`, `RegisterService.java`, `RegisterRequest.java` |
| Logout | `Logout/LogoutButton.jsx` (shown on the Profile page) | `logout/LogoutController.java`, `LogoutService.java` |
| Enroll / remove course | `EnrollRemove/EnrollRemoveCoursesPage.jsx` | `enrollremove/EnrollRemoveController.java`, `EnrollRemoveService.java`, `CourseCatalogItem.java`, plus the admin CRUD `EnrollmentCrudController.java` / `EnrollmentCrudService.java` |
| Login state used by every page | `AuthContext.jsx` | |

### Tayo

| Feature | Frontend (`frontend/src/Tayo/`) | Backend (`.../thumbshield/tayo/`) |
|---|---|---|
| Learner dashboard (Home / focus setup) | `Dashboard/LearnerDashboardPage.jsx`, `DistractionTest.jsx`, `useDashboard.js` | `dashboard/LearnerDashboardController.java`, `DashboardService.java`, `LearnerDashboard.java` |
| Educator dashboard | `Dashboard/EducatorDashboardPage.jsx` | `dashboard/EducatorDashboardController.java`, `EducatorDashboard.java` |
| Profile page | `Profile/ProfilePage.jsx` | `profile/ProfileController.java`, `ProfileService.java`, `ProfileResponse.java`, `UpdateProfileRequest.java`, `ChangePasswordRequest.java` |
| Lesson page (cards + quiz) | `Lesson/LessonPage.jsx` | |
| Progress page | `Progress/ProgressPage.jsx` | |
| Upload lessons (educator: PDF to cards + quiz) | `Dashboard/UploadLessonsPage.jsx`, `Dashboard/UploadPdf.jsx`, `Lesson/LessonPreviewPage.jsx` | `pdfreviewer/PdfUploadController.java`, `PdfReviewerService.java`, `ReviewerBuilder.java`, `UploadResult.java` |
| CRUD routes (`/api/courses`, `/api/decks`, ...) | | `crud/*Controller.java`, `crud/*Service.java` |

### Shared (`common/`)
Code that everyone uses and no single feature owns:
- Frontend `frontend/src/common/`: `api.js` and `components/` (Layout, Field, Icons, ThemeToggle, Tile).
  `App.jsx` (routes), `main.jsx` and `theme.css` stay at the top of `src/`.
- Backend `.../thumbshield/common/`: `entity/`, `repository/`, `security/` (token check and role rules), `config/` (CORS, demo data), `exception/`, `service/` (PasswordService, CrudService), `dto/UserSummary.java`.

API URLs did not change, so the frontend, the Postman collection and `static/index.html` work as before.
The Java base package was renamed from `com.csit321g5.projectname` to `com.csit321g5.thumbshield`.
