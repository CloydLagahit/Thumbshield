import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../../Lagahit/AuthContext.jsx';
import Icon from './Icons.jsx';
import ThemeToggle from './ThemeToggle.jsx';

const LINKS = {
  LEARNER: [
    { to: '/', label: 'Focus', icon: 'focus' },
    { to: '/courses', label: 'Courses', icon: 'courses' },
    { to: '/lesson', label: 'My lesson', icon: 'lesson' },
    { to: '/progress', label: 'My progress', icon: 'progress' },
    { to: '/profile', label: 'Profile', icon: 'profile' },
  ],
  EDUCATOR: [
    { to: '/educator', label: 'Dashboard', icon: 'educator' },
    { to: '/educator/upload', label: 'Upload lessons', icon: 'upload' },
    { to: '/profile', label: 'Profile', icon: 'profile' },
  ],
  ADMIN: [{ to: '/profile', label: 'Profile', icon: 'profile' }],
};

// This is a "layout route": the nav bar is drawn once here, and <Outlet /> is the spot
// where React Router puts whichever page matches the address bar.
// Desktop: links in the top bar. Phone: links become a bottom tab bar (easier for thumbs).
export default function Layout() {
  const { user } = useAuth();
  const links = LINKS[user.role] ?? [];
  return (
    <div className="shell">
      <header className="topbar">
        <span className="brand">ThumbShield</span>
        <nav className="top-links" aria-label="Main">
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} end className={({ isActive }) => (isActive ? 'active' : '')}>{l.label}</NavLink>
          ))}
        </nav>
        <ThemeToggle />
      </header>
      <main className="page"><Outlet /></main>
      <nav className="tabbar" aria-label="Main">
        {links.map((l) => (
          <NavLink key={l.to} to={l.to} end className={({ isActive }) => (isActive ? 'active' : '')}>
            <Icon name={l.icon} />
            <span>{l.label}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
