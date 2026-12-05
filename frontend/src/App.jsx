import { Navigate, Outlet, Route, Routes } from 'react-router-dom';
import { useAuth } from './Lagahit/AuthContext.jsx';
import Layout from './common/components/Layout.jsx';
import LoginPage from './Lagahit/Login/LoginPage.jsx';
import RegisterPage from './Lagahit/Register/RegisterPage.jsx';
import LearnerDashboardPage from './Tayo/Dashboard/LearnerDashboardPage.jsx';
import EnrollRemoveCoursesPage from './Lagahit/EnrollRemove/EnrollRemoveCoursesPage.jsx';
import LessonPage from './Tayo/Lesson/LessonPage.jsx';
import ProgressPage from './Tayo/Progress/ProgressPage.jsx';
import ProfilePage from './Tayo/Profile/ProfilePage.jsx';
import EducatorDashboardPage from './Tayo/Dashboard/EducatorDashboardPage.jsx';
import UploadLessonsPage from './Tayo/Dashboard/UploadLessonsPage.jsx';
import LessonPreviewPage from './Tayo/Lesson/LessonPreviewPage.jsx';

// Where each kind of user lands after login.
export const homeFor = (user) =>
  user?.role === 'EDUCATOR' ? '/educator' : user?.role === 'ADMIN' ? '/profile' : '/';

// Route guard 1: only logged-in users get through. Everyone else is sent to /login.
function RequireLogin() {
  const { user, checking } = useAuth();
  if (checking) return <p className="center-note">Loading…</p>;
  if (!user) return <Navigate to="/login" replace />;
  return <Outlet />;
}

// Route guard 2: only one role gets through (e.g. only LEARNER or only EDUCATOR).
function RoleOnly({ role }) {
  const { user } = useAuth();
  if (user.role !== role) return <Navigate to={homeFor(user)} replace />;
  return <Outlet />;
}

export default function App() {
  const { user } = useAuth();
  return (
    <Routes>
      {/* Pages WITHOUT the nav bar */}
      <Route path="/login" element={user ? <Navigate to={homeFor(user)} replace /> : <LoginPage />} />
      <Route path="/register" element={user ? <Navigate to={homeFor(user)} replace /> : <RegisterPage />} />

      {/* Pages WITH the nav bar: login check -> Layout (nav + Outlet) -> role check -> the page */}
      <Route element={<RequireLogin />}>
        <Route element={<Layout />}>
          <Route path="/profile" element={<ProfilePage />} />

          <Route element={<RoleOnly role="LEARNER" />}>
            <Route path="/" element={<LearnerDashboardPage />} />
            <Route path="/courses" element={<EnrollRemoveCoursesPage />} />
            <Route path="/lesson" element={<LessonPage />} />
            <Route path="/progress" element={<ProgressPage />} />
          </Route>

          <Route element={<RoleOnly role="EDUCATOR" />}>
            <Route path="/educator" element={<EducatorDashboardPage />} />
            <Route path="/educator/upload" element={<UploadLessonsPage />} />
            <Route path="/educator/lessons/:deckId" element={<LessonPreviewPage />} />
          </Route>

          {/* Any other address goes home (and the role check sends each user to their own home) */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Route>
    </Routes>
  );
}
