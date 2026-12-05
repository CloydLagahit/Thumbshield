// LAGAHIT - Logout feature.
// Ends the session on the server (POST /api/auth/logout), clears the saved token, then goes to /login.
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

export default function LogoutButton() {
  const { logout } = useAuth();
  const navigate = useNavigate();

  async function onLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  return <button type="button" className="btn btn-soft btn-block" onClick={onLogout}>Log out</button>;
}
