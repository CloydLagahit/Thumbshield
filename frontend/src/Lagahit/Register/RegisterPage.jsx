// LAGAHIT - Register page
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';
import { homeFor } from '../../App.jsx';
import Field from '../../common/components/Field.jsx';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fname: '', lname: '', email: '', password: '', role: 'LEARNER', teachingCourse: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  // One handler for every input: the input's id is also the field name.
  const set = (e) => setForm({ ...form, [e.target.id]: e.target.value });

  async function onSubmit(e) {
    e.preventDefault();
    setError('');
    if (form.password.length < 8) { setError('Password must be at least 8 characters.'); return; }
    setBusy(true);
    try {
      const body = { ...form, email: form.email.trim() };
      if (form.role !== 'EDUCATOR') delete body.teachingCourse;   // only teachers have this field
      const user = await register(body);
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
          <span className="brand">Create account</span>
          <p className="sub">Join ThumbShield in a minute.</p>
          {error && <div className="msg err" role="alert">{error}</div>}
          <form onSubmit={onSubmit}>
            <div className="two-col">
              <Field label="First name" id="fname" required value={form.fname} onChange={set} />
              <Field label="Last name" id="lname" required value={form.lname} onChange={set} />
            </div>
            <Field label="Email" id="email" type="email" autoComplete="username" required value={form.email} onChange={set} />
            <Field label="Password (8 to 64 characters)" id="password" type="password" autoComplete="new-password" required value={form.password} onChange={set} />
            <Field label="I am a" id="role">
              <select id="role" value={form.role} onChange={set}>
                <option value="LEARNER">Learner</option>
                <option value="EDUCATOR">Educator</option>
              </select>
            </Field>
            {form.role === 'EDUCATOR' && (
              <Field label="What course do you teach?" id="teachingCourse" required maxLength={150}
                placeholder="e.g. CSIT321 Applications Development" value={form.teachingCourse} onChange={set} />
            )}
            <button className="btn btn-block" disabled={busy}>{busy ? 'Creating…' : 'Create account'}</button>
          </form>
          <p className="auth-foot">Already have an account? <Link to="/login">Log in</Link></p>
        </div>
      </div>
    </div>
  );
}
