// TAYO - Progress page
import { Link } from 'react-router-dom';
import Tile from '../../common/components/Tile.jsx';
import useDashboard from '../Dashboard/useDashboard.js';

const pct = (v) => (v === null || v === undefined ? 'No data' : `${v}%`);

export default function ProgressPage() {
  const { data, error, loading } = useDashboard('/api/dashboard/learner');
  if (loading) return <p className="center-note">Loading…</p>;
  if (error) return <div className="msg err" role="alert">{error}</div>;
  const { focus, week, reviewQueueDue, courses } = data;

  return (
    <div className="stack">
      <div>
        <span className="eyebrow">My progress</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>Your week at a glance</h1>
      </div>

      <section className="card">
        <span className="eyebrow">Today</span>
        <p style={{ margin: '6px 0 10px' }}>{focus.todayMin} of {focus.dailyGoalMin} minutes ({focus.goalPercent}%)</p>
        <div className="bar" role="progressbar" aria-valuenow={focus.goalPercent} aria-valuemin="0" aria-valuemax="100">
          <i style={{ width: `${Math.min(100, focus.goalPercent)}%` }} />
        </div>
      </section>

      <div className="tiles">
        <Tile value={week.focusMin} label="focus minutes this week" />
        <Tile value={week.sessionsCompleted} label="sessions completed" />
        <Tile value={reviewQueueDue} label="cards due for review" />
        <Tile value={week.exitAttempts} label="exit attempts" />
        <Tile value={week.returnedToLesson} label="returned to lesson" />
        <Tile value={pct(week.checkpointAccuracyPercent)} label="checkpoint accuracy" />
        <Tile value={pct(week.swipeAccuracyPercent)} label="swipe accuracy" />
      </div>

      <section className="card">
        <span className="eyebrow">My courses</span>
        <div className="list" style={{ marginTop: 12 }}>
          {courses.length === 0 && <p className="muted">You are not enrolled in a course yet.</p>}
          {courses.map((c) => (
            <div className="list-item" key={c.courseId}>
              <h3>{c.courseCode} · {c.title}</h3>
              {c.decks.map((d) => <div key={d.deckId} className="muted" style={{ fontSize: 14 }}>{d.title} · {d.cardCount} cards</div>)}
            </div>
          ))}
        </div>
        <Link to="/lesson" className="btn btn-block" style={{ marginTop: 16 }}>Continue learning</Link>
      </section>
    </div>
  );
}
