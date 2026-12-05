// TAYO - Educator "Upload lessons" page
import { Link } from 'react-router-dom';
import UploadPdf from './UploadPdf.jsx';
import useDashboard from './useDashboard.js';

// The teacher uploads a lesson PDF here, and sees the lessons already uploaded for each course.
export default function UploadLessonsPage() {
  const { data, error, loading, reload } = useDashboard('/api/dashboard/educator');
  if (loading && !data) return <p className="center-note">Loading…</p>;
  if (error) return <div className="msg err" role="alert">{error}</div>;
  const { courses } = data;

  return (
    <div className="stack" style={{ maxWidth: 680, margin: '0 auto' }}>
      <div>
        <span className="eyebrow">Educator</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>Upload lessons</h1>
        <p className="sub">Your students will see your lessons in their My lesson page.</p>
      </div>

      {courses.length === 0
        ? <p className="muted">You have no course yet, so there is nowhere to put a lesson.</p>
        : <UploadPdf courses={courses} onUploaded={reload} />}

      <section className="card">
        <span className="eyebrow">Your uploaded lessons</span>
        <div className="list" style={{ marginTop: 12 }}>
          {courses.map((c) => (
            <div className="list-item" key={c.courseId}>
              <h3>{c.courseCode} · {c.title}</h3>
              {c.decks.length === 0 && <p className="muted" style={{ fontSize: 14 }}>No lessons uploaded yet.</p>}
              {c.decks.map((d) => (
                <div key={d.deckId} style={{ marginTop: 6 }}>
                  <Link to={`/educator/lessons/${d.deckId}`}>{d.title}</Link>
                  <span className="muted" style={{ fontSize: 14 }}> · {d.cardCount} cards</span>
                </div>
              ))}
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
