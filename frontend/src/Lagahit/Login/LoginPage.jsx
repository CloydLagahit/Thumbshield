// LAGAHIT - Login page
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';
import { homeFor } from '../../App.jsx';
import Field from '../../common/components/Field.jsx';
import ThemeToggle from '../../common/components/ThemeToggle.jsx';

const DEMOS = [
  ['Learner', 'learner@thumbshield.local', 'Learner123!'],
  ['Educator', 'educator@thumbshield.local', 'Educator123!'],
];

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function onSubmit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const user = await login(email.trim(), password);
      navigate(homeFor(user), { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-wrap">
      <div className="auth-card">
        <div className="card">
          <span className="brand">ThumbShield</span>
          <p className="sub">A little focus. A lot more learning.</p>
          {error && <div className="msg err" role="alert">{error}</div>}
          <form onSubmit={onSubmit}>
            <Field label="Email" id="email" type="email" autoComplete="username" required value={email} onChange={(e) => setEmail(e.target.value)} />
            <Field label="Password" id="password" type="password" autoComplete="current-password" required value={password} onChange={(e) => setPassword(e.target.value)} />
            <button className="btn btn-block" disabled={busy}>{busy ? 'Logging in…' : 'Log in'}</button>
          </form>
          <div className="demo-row">
            Demo:
            {DEMOS.map(([label, e, p]) => (
              <button key={label} type="button" className="chip" onClick={() => { setEmail(e); setPassword(p); }}>{label}</button>
            ))}
          </div>
          <p className="auth-foot">New here? <Link to="/register">Create an account</Link></p>
        </div>
        <div style={{ display: 'flex', justifyContent: 'center', marginTop: 16 }}><ThemeToggle /></div>
      </div>
    </div>
  );
}
