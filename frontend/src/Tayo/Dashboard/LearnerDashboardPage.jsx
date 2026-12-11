// TAYO - Learner dashboard (Home / focus setup)
//LearnerDashboardPage.jsx is the Focus screen and has two faces.
import { useEffect, useMemo, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../common/api.js';
import { useAuth } from '../../Lagahit/AuthContext.jsx';
import DistractionTest from './DistractionTest.jsx';
import useDashboard from './useDashboard.js';

const pad = (n) => String(n).padStart(2, '0');
// The backend stores LocalDateTime (no timezone), so send the phone's local time, e.g. 2026-11-30T17:25:00.
const localIso = (d) =>
  `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;

// The "Focus setup" screen: pick minutes, deck and distraction apps, then start a session.
export default function LearnerDashboardPage() {
  const { user } = useAuth();
  const { data, error, loading, reload } = useDashboard('/api/dashboard/learner');
  const [apps, setApps] = useState([]);
  const [picked, setPicked] = useState({});      // appId -> true/false
  const [deckId, setDeckId] = useState(null);
  const [minutes, setMinutes] = useState(25);
  const [panel, setPanel] = useState(null);       // 'deck' | 'apps' | null
  const [session, setSession] = useState(null);   // the session we started here
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [note, setNote] = useState('');
  const [newApp, setNewApp] = useState('');     // name typed in the "add an app" box
  const resumed = useRef(false);              // resume a server-side session only once, on first load

  const decks = useMemo(
    () => (data ? data.courses.flatMap((c) => c.decks.map((d) => ({ ...d, courseCode: c.courseCode }))) : []),
    [data]
  );
  const deck = decks.find((d) => d.deckId === deckId) ?? decks[0];

  // Load this learner's blocked apps once.
  useEffect(() => {
    api('GET', '/api/dashboard/learner/apps')
      .then((mine) => {
        setApps(mine);
        setPicked(Object.fromEntries(mine.map((a) => [a.blockedAppId, true])));
      })
      .catch(() => setApps([]));
  }, [user.userId]);

  // Add a distraction app to this learner's list (it is selected right away).
  async function addApp(e) {
    e.preventDefault();
    const label = newApp.trim();
    if (!label) return;
    if (apps.some((a) => a.appLabel?.toLowerCase() === label.toLowerCase())) { setNote('You already added that app.'); return; }
    setNote('');
    try {
      const made = await api('POST', '/api/dashboard/learner/apps', { appLabel: label });
      setApps((list) => [...list, made]);
      setPicked((p) => ({ ...p, [made.blockedAppId]: true }));
      setNewApp('');
    } catch (err) {
      setNote(err.message);
    }
  }

  // Remove one of this learner's apps (the server refuses if it already has saved test history).
  async function removeApp(app) {
    setNote('');
    try {
      await api('DELETE', `/api/dashboard/learner/apps/${app.blockedAppId}`);
      setApps((list) => list.filter((a) => a.blockedAppId !== app.blockedAppId));
      setPicked(({ [app.blockedAppId]: _gone, ...rest }) => rest);
    } catch (err) {
      setNote(err.message);
    }
  }

  // If the server already has an ACTIVE session for this learner, resume its countdown.
  useEffect(() => {
    if (data?.activeSession && !resumed.current) {
      resumed.current = true;
      const a = data.activeSession;
      const elapsed = a.startTime ? Math.max(0, Math.floor((Date.now() - new Date(a.startTime).getTime()) / 1000)) : 0;
      setSession({ sessionId: a.sessionId, plannedMin: a.plannedMin, deckId: a.deckId ?? null });
      setSecondsLeft(Math.max(0, a.plannedMin * 60 - elapsed));
    }
  }, [data]);

  // Countdown: runs once per second while a session is active.
  useEffect(() => {
    if (!session) return;
    const id = setInterval(() => setSecondsLeft((s) => (s > 0 ? s - 1 : 0)), 1000);
    return () => clearInterval(id);
  }, [session]);

  async function start() {
    setNote('');
    try {
      const created = await api('POST', '/api/focus-sessions', {
        learner: { userId: user.userId },
        deck: deck ? { deckId: deck.deckId } : null,
        plannedMin: minutes,
        startTime: localIso(new Date()),
        status: 'ACTIVE',
      });
      setSession({ sessionId: created.sessionId, plannedMin: minutes, deckId: deck?.deckId ?? null });
      setSecondsLeft(minutes * 60);
    } catch (err) {
      setNote(err.message);
    }
  }

  async function finish(status) {
    setNote('');
    try {
      await api('PUT', `/api/focus-sessions/${session.sessionId}`, {
        learner: { userId: user.userId },
        deck: session.deckId ? { deckId: session.deckId } : null,
        plannedMin: session.plannedMin,
        startTime: localIso(new Date(Date.now() - (session.plannedMin * 60 - secondsLeft) * 1000)),
        endTime: localIso(new Date()),
        status,
      });
      setSession(null);
      reload();
    } catch (err) {
      setNote(err.message);
    }
  }

  if (loading && !data) return <p className="center-note">Loading your dashboard…</p>;
  if (error) return <div className="msg err" role="alert">{error}</div>;

  const selectedApps = apps.filter((a) => picked[a.blockedAppId]);

  if (session) {
    const total = session.plannedMin * 60;
    const pctDone = Math.round(((total - secondsLeft) / total) * 100);
    return (
      <div style={{ maxWidth: 560, margin: '0 auto' }}>
      <div className="card">
        <span className="eyebrow">Focus session</span>
        <div className="timer" aria-live="polite">{pad(Math.floor(secondsLeft / 60))}:{pad(secondsLeft % 60)}</div>
        <div className="bar" aria-hidden="true"><i style={{ width: `${pctDone}%` }} /></div>
        <p className="sub" style={{ margin: '12px 0 18px' }}>
          {secondsLeft === 0 ? 'Time is up. Nice work!' : `Stay with your lesson. ${selectedApps.length} distraction app(s) will ask a quick question.`}
        </p>
        {note && <div className="msg err" role="alert">{note}</div>}
        <div className="btn-row">
          <Link className="btn btn-outline" to="/lesson">Open lesson</Link>
          {secondsLeft === 0
            ? <button className="btn" onClick={() => finish('COMPLETED')}>Finish</button>
            : <button className="btn btn-soft" onClick={() => finish('CANCELLED')}>End early</button>}
        </div>
      </div>
      <DistractionTest sessionId={session.sessionId} deckId={session.deckId} apps={selectedApps} />
      </div>
    );
  }

  return (
    <div className="grid-2">
      <section>
        <span className="eyebrow">ThumbShield</span>
        <h1 className="hero">A little focus. A lot more learning.</h1>
        <p className="sub">Welcome back, {data.learner.fname}. Your next {minutes} minutes, protected.</p>

        <div className="card inner" style={{ marginTop: 20 }}>
          <span className="eyebrow" style={{ color: 'var(--muted)' }}>Your micro-deck</span>
          {deck ? (
            <>
              <div className="deck-name">{deck.title}</div>
              <span className="muted" style={{ fontSize: 14 }}>{deck.courseCode} · {deck.cardCount} one-minute cards</span>
            </>
          ) : <p className="muted" style={{ marginTop: 6 }}>No deck yet. Join a course on the Courses page to get your teacher's lessons.</p>}
        </div>

        <h2 className="eyebrow" style={{ color: 'var(--muted)', margin: '22px 0 0' }}>Distraction apps</h2>
        {selectedApps.length === 0 && <p className="muted" style={{ marginTop: 8 }}>No apps selected.</p>}
        {selectedApps.map((a) => (
          <div className="app-row" key={a.blockedAppId}>
            <span>{a.appLabel}</span><span className="tag">Selected</span>
          </div>
        ))}
        <p className="muted" style={{ fontSize: 13, marginTop: 10 }}>
          {selectedApps.length} app(s) will trigger a retrieval question when you come back.
        </p>
      </section>

      <aside className="card stack">
        <span className="eyebrow">Session setup</span>
        <div className="stepper">
          <button type="button" aria-label="Fewer minutes" onClick={() => setMinutes((m) => Math.max(5, m - 5))}>−</button>
          <output aria-live="polite">{minutes} minutes</output>
          <button type="button" aria-label="More minutes" onClick={() => setMinutes((m) => Math.min(120, m + 5))}>+</button>
        </div>
        <div className="btn-row">
          <button type="button" className="btn btn-soft" onClick={() => setPanel(panel === 'deck' ? null : 'deck')}>Change deck</button>
          <button type="button" className="btn btn-soft" onClick={() => setPanel(panel === 'apps' ? null : 'apps')}>Choose apps</button>
        </div>

        {panel === 'deck' && (
          <div className="picker">
            {decks.length === 0 && <p className="muted">No decks available.</p>}
            {decks.map((d) => (
              <button key={d.deckId} className="pick" aria-pressed={d.deckId === deck?.deckId} onClick={() => { setDeckId(d.deckId); setPanel(null); }}>
                <span>{d.title}</span><span className="muted">{d.cardCount} cards</span>
              </button>
            ))}
          </div>
        )}
        {panel === 'apps' && (
          <div className="picker">
            {apps.length === 0 && <p className="muted">No apps yet. Type one below.</p>}
            {apps.map((a) => (
              <div className="pick-row" key={a.blockedAppId}>
                <button type="button" className="pick" aria-pressed={Boolean(picked[a.blockedAppId])} onClick={() => setPicked({ ...picked, [a.blockedAppId]: !picked[a.blockedAppId] })}>
                  <span>{a.appLabel}</span><span className="tag">{picked[a.blockedAppId] ? 'Selected' : 'Off'}</span>
                </button>
                <button type="button" className="btn btn-text pick-remove" aria-label={`Remove ${a.appLabel}`} onClick={() => removeApp(a)}>Remove</button>
              </div>
            ))}
            <form className="add-app" onSubmit={addApp}>
              <label htmlFor="new-app" className="eyebrow" style={{ color: 'var(--muted)' }}>Add an app to block</label>
              <div className="add-app-row field">
                <input id="new-app" value={newApp} onChange={(e) => setNewApp(e.target.value)} placeholder="Type an app, e.g. TikTok" maxLength={40} aria-label="Add your own distraction app" />
                <button type="submit" className="btn" disabled={!newApp.trim()}>Add</button>
              </div>
            </form>
          </div>
        )}

        {note && <div className="msg err" role="alert">{note}</div>}
        <button type="button" className="btn btn-block" onClick={start}>Start focus session</button>
        <Link to="/progress" className="btn btn-text btn-block">View my progress</Link>
      </aside>
    </div>
  );
}
