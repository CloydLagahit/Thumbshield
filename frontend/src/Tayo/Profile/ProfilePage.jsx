// TAYO - Profile page
import { useEffect, useState } from 'react';
import { api } from '../../common/api.js';
import { useAuth } from '../../Lagahit/AuthContext.jsx';
import Field from '../../common/components/Field.jsx';
import LogoutButton from '../../Lagahit/Logout/LogoutButton.jsx';

const toNum = (v) => (v === '' || v === null ? null : Number(v));

export default function ProfilePage() {
  const { user, updateUser } = useAuth();
  const [form, setForm] = useState(null);
  const [status, setStatus] = useState({ type: '', text: '' });
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '' });
  const [pwStatus, setPwStatus] = useState({ type: '', text: '' });

  useEffect(() => {
    api('GET', '/api/profile').then(setForm).catch((err) => setStatus({ type: 'err', text: err.message }));
  }, []);

  const set = (e) => setForm({ ...form, [e.target.id]: e.target.value });

  async function save(e) {
    e.preventDefault();
    setStatus({ type: '', text: '' });
    const body = { fname: form.fname, lname: form.lname, email: form.email };
    if (form.role === 'LEARNER') {
      Object.assign(body, {
        dailyFocusGoalMin: toNum(form.dailyFocusGoalMin), preferredContentMode: form.preferredContentMode,
        strictnessTier: form.strictnessTier, passThreshold: toNum(form.passThreshold), cooldownSec: toNum(form.cooldownSec),
      });
    }
    if (form.role === 'EDUCATOR') Object.assign(body, { teachingCourse: form.teachingCourse });
    try {
      const saved = await api('PUT', '/api/profile', body);
      setForm(saved);
      updateUser({ fname: saved.fname, lname: saved.lname, email: saved.email });
      setStatus({ type: 'ok', text: 'Profile saved.' });
    } catch (err) {
      setStatus({ type: 'err', text: err.message });
    }
  }

  async function changePassword(e) {
    e.preventDefault();
    setPwStatus({ type: '', text: '' });
    try {
      await api('PUT', '/api/profile/password', pw);
      setPw({ currentPassword: '', newPassword: '' });
      setPwStatus({ type: 'ok', text: 'Password changed. Your other devices were logged out.' });
    } catch (err) {
      setPwStatus({ type: 'err', text: err.message });
    }
  }

  if (!form) return status.text ? <div className="msg err" role="alert">{status.text}</div> : <p className="center-note">Loading…</p>;

  return (
    <div className="stack" style={{ maxWidth: 680, margin: '0 auto' }}>
      <div>
        <span className="eyebrow">Profile</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>{user.fname} {user.lname}</h1>
        <p className="sub">{form.role.charAt(0) + form.role.slice(1).toLowerCase()} account</p>
      </div>

      <form className="card" onSubmit={save}>
        <span className="eyebrow">My details</span>
        <div style={{ height: 12 }} />
        {status.text && <div className={`msg ${status.type}`} role="status">{status.text}</div>}
        <div className="two-col">
          <Field label="First name" id="fname" required value={form.fname} onChange={set} />
          <Field label="Last name" id="lname" required value={form.lname} onChange={set} />
        </div>
        <Field label="Email" id="email" type="email" required value={form.email} onChange={set} />

        {form.role === 'LEARNER' && (
          <>
            <div className="two-col">
              <Field label="Daily focus goal (minutes)" id="dailyFocusGoalMin" type="number" min="1" max="1440" value={form.dailyFocusGoalMin ?? ''} onChange={set} />
              <Field label="Preferred content" id="preferredContentMode">
                <select id="preferredContentMode" value={form.preferredContentMode} onChange={set}>
                  <option value="TEXT">Text</option><option value="DIAGRAM">Diagram</option><option value="AUDIO">Audio</option>
                </select>
              </Field>
            </div>
            <div className="two-col">
              <Field label="Strictness" id="strictnessTier">
                <select id="strictnessTier" value={form.strictnessTier} onChange={set}>
                  <option value="HARD_BLOCK">Hard block</option><option value="DELAYED_ENTRY">Delayed entry</option>
                </select>
              </Field>
              <Field label="Pass threshold (1 to 10)" id="passThreshold" type="number" min="1" max="10" value={form.passThreshold ?? ''} onChange={set} />
            </div>
            <Field label="Cooldown (seconds)" id="cooldownSec" type="number" min="0" max="3600" value={form.cooldownSec ?? ''} onChange={set} />
          </>
        )}
        {form.role === 'EDUCATOR' && (
          <Field label="Course you teach" id="teachingCourse" maxLength={150} value={form.teachingCourse ?? ''} onChange={set} />
        )}
        <button className="btn btn-block">Save profile</button>
      </form>

      <form className="card" onSubmit={changePassword}>
        <span className="eyebrow">Change password</span>
        <div style={{ height: 12 }} />
        {pwStatus.text && <div className={`msg ${pwStatus.type}`} role="status">{pwStatus.text}</div>}
        <Field label="Current password" id="currentPassword" type="password" autoComplete="current-password" required value={pw.currentPassword} onChange={(e) => setPw({ ...pw, currentPassword: e.target.value })} />
        <Field label="New password (8 to 64 characters)" id="newPassword" type="password" autoComplete="new-password" required minLength={8} value={pw.newPassword} onChange={(e) => setPw({ ...pw, newPassword: e.target.value })} />
        <button className="btn btn-outline btn-block">Change password</button>
      </form>

      <LogoutButton />
    </div>
  );
}
