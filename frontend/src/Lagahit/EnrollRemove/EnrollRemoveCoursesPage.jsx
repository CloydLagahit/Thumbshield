// LAGAHIT - Enroll / remove courses page
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../common/api.js';

// Browse every course and join or leave it. Joining is what makes its decks show up in My lesson.
export default function EnrollRemoveCoursesPage() {
  const [courses, setCourses] = useState(null);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  useEffect(() => {
    api('GET', '/api/dashboard/learner/courses')
      .then(setCourses)
      .catch((err) => setError(err.message));
  }, []);

  async function toggle(course) {
    setBusyId(course.courseId);
    setError('');
    try {
      await api(course.enrolled ? 'DELETE' : 'POST', `/api/dashboard/learner/courses/${course.courseId}/enroll`);
      // Update just this row in the list instead of reloading everything.
      setCourses((list) => list.map((c) => (c.courseId === course.courseId ? { ...c, enrolled: !c.enrolled } : c)));
    } catch (err) {
      setError(err.message);
    } finally {
      setBusyId(null);
    }
  }

  if (!courses && !error) return <p className="center-note">Loading courses…</p>;
  const joined = (courses ?? []).filter((c) => c.enrolled && !c.mine).length;

  return (
    <div className="stack" style={{ maxWidth: 760, margin: '0 auto' }}>
      <div>
        <span className="eyebrow">Courses</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>Find your course</h1>
        <p className="sub">Join your teacher's course to unlock the lessons they upload. You have joined {joined}.</p>
      </div>

      {error && <div className="msg err" role="alert">{error}</div>}
      {courses && courses.length === 0 && <p className="center-note">No courses have been created yet.</p>}

      <div className="list">
        {(courses ?? []).map((c) => (
          <article className="card course-row" key={c.courseId}>
            <div className="course-info">
              <span className="eyebrow">{c.courseCode}</span>
              <h2 className="course-title">{c.title}</h2>
              {c.description && <p className="muted">{c.description}</p>}
              <p className="muted" style={{ fontSize: 13, marginTop: 4 }}>{c.mine ? 'Your own lessons' : c.educatorName} · {c.deckCount} deck(s)</p>
            </div>
            {c.mine ? (
              <span className="tag">Made by you</span>
            ) : (
              <button
                type="button"
                className={c.enrolled ? 'btn btn-soft' : 'btn'}
                disabled={busyId === c.courseId}
                onClick={() => toggle(c)}
              >
                {c.enrolled ? 'Leave' : 'Join'}
              </button>
            )}
          </article>
        ))}
      </div>

      {joined > 0 && <Link to="/lesson" className="btn btn-block">Go to my lesson</Link>}
    </div>
  );
}
