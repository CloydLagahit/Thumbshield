// LAGAHIT - Login / Register / Logout state (shared by every page)
import { createContext, useContext, useEffect, useState } from 'react';
import { api, loadAuth, saveAuth, setUnauthorizedHandler } from '../common/api.js';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => loadAuth()?.user ?? null);
  const [checking, setChecking] = useState(() => Boolean(loadAuth()?.token));

  // If any request comes back 401 the token is dead, so forget it.
  useEffect(() => {
    setUnauthorizedHandler(() => { saveAuth(null); setUser(null); });
  }, []);

  // On app start, ask the server whether the saved token is still valid.
  useEffect(() => {
    if (!loadAuth()?.token) return;
    api('GET', '/api/auth/me')
      .then((me) => setUser(me))
      .catch(() => { saveAuth(null); setUser(null); })
      .finally(() => setChecking(false));
  }, []);

  async function login(email, password) {
    const res = await api('POST', '/api/auth/login', { email, password });
    saveAuth({ token: res.token, user: res.user });
    setUser(res.user);
    return res.user;
  }

  async function register(form) {
    await api('POST', '/api/auth/register', form);
    return login(form.email, form.password);
  }

  async function logout() {
    try { await api('POST', '/api/auth/logout'); } catch { /* token may already be dead */ }
    saveAuth(null);
    setUser(null);
  }

  function updateUser(patch) {
    setUser((u) => {
      const next = { ...u, ...patch };
      const auth = loadAuth();
      if (auth) saveAuth({ ...auth, user: next });
      return next;
    });
  }

  return (
    <AuthContext.Provider value={{ user, checking, login, register, logout, updateUser }}>
      {children}
    </AuthContext.Provider>
  );
}
