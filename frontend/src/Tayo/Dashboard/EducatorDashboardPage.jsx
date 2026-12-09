// TAYO - Educator dashboard
import { Link } from 'react-router-dom';
import Tile from '../../common/components/Tile.jsx';
import useDashboard from './useDashboard.js';

const pct = (v) => (v === null || v === undefined ? 'No data' : `${v}%`);

export default function EducatorDashboardPage() {
  const { data, error, loading } = useDashboard('/api/dashboard/educator');
  if (loading) return <p className="center-note">Loading…</p>;
  if (error) return <div className="msg err" role="alert">{error}</div>;
  const { educator, totals, courses } = data;

  return (
    <div className="stack">
      <div>
        <span className="eyebrow">Educator dashboard</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>Hello, {educator.fname}</h1>
        <p className="sub">How learners are doing in your courses.</p>
        <Link className="btn" to="/educator/upload" style={{ marginTop: 14 }}>Upload lessons</Link>
      </div>

      <div className="tiles">
        <Tile value={totals.courses} label="courses" />
        <Tile value={totals.decks} label="decks" />
        <Tile value={totals.cards} label="micro-cards" />
        <Tile value={totals.learners} label="learners" />
      </div>

      <section className="card">
        <span className="eyebrow">Courses</span>
        {courses.length === 0 ? <p className="muted" style={{ marginTop: 10 }}>No courses yet.</p> : (
          <table className="table" style={{ marginTop: 10 }}>
            <thead><tr><th>Course</th><th>Learners</th><th>Decks</th><th>Cards</th><th>Avg mastery</th><th>Checkpoint acc.</th><th>Exits</th></tr></thead>
            <tbody>
              {courses.map((c) => (
                <tr key={c.courseId}>
                  <td data-label="Course"><b>{c.courseCode}</b> {c.title}</td>
                  <td data-label="Learners">{c.enrolledLearners}</td>
                  <td data-label="Decks">{c.deckCount}</td>
                  <td data-label="Cards">{c.cardCount}</td>
                  <td data-label="Avg mastery">{c.averageMastery ?? 'No data'}</td>
                  <td data-label="Checkpoint acc.">{pct(c.checkpointAccuracyPercent)}</td>
                  <td data-label="Exits">{c.exitAttempts}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  );
}
