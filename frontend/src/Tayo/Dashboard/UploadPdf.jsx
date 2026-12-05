// TAYO - Upload a lesson (PDF) -> short cards + quiz questions. Used on the EDUCATOR upload page.
import { useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../../common/api.js';

const MAX_MB = 10;

// Props: courses = the teacher's courses (for the dropdown), onUploaded = tell the parent to reload.
export default function UploadPdf({ courses, onUploaded }) {
  const navigate = useNavigate();
  const fileRef = useRef(null);                       // lets us clear the file input after upload
  const [courseId, setCourseId] = useState(courses[0]?.courseId ?? '');
  const [file, setFile] = useState(null);
  const [title, setTitle] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  function pick(e) {
    const chosen = e.target.files[0] ?? null;
    setError('');
    if (chosen && !chosen.name.toLowerCase().endsWith('.pdf')) { setError('Please choose a PDF file.'); setFile(null); return; }
    if (chosen && chosen.size > MAX_MB * 1024 * 1024) { setError(`That file is larger than ${MAX_MB} MB.`); setFile(null); return; }
    setFile(chosen);
  }

  async function upload(e) {
    e.preventDefault();                               // stop the browser from reloading the page
    if (!courseId) { setError('Choose a course first.'); return; }
    if (!file) { setError('Choose a PDF first.'); return; }
    setBusy(true);
    setError('');
    try {
      const form = new FormData();
      form.append('file', file);
      form.append('courseId', courseId);
      if (title.trim()) form.append('title', title.trim());
      const made = await api('POST', '/api/dashboard/educator/upload', form);
      setFile(null);
      setTitle('');
      if (fileRef.current) fileRef.current.value = '';
      onUploaded?.();
      navigate(`/educator/lessons/${made.deckId}`);   // after the form saves, go to the new lesson's page
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="card" onSubmit={upload}>
      <span className="eyebrow">Upload lessons</span>
      <p className="muted" style={{ margin: '6px 0 14px' }}>
        Upload Lessons here. ThumbShield turns your lesson PDF into short cards and a quick quiz,
        so your students can pick it in their My lesson page and study it.
      </p>
      {error && <div className="msg err" role="alert">{error}</div>}

      <div className="field">
        <label htmlFor="course">Course</label>
        <select id="course" value={courseId} onChange={(e) => setCourseId(e.target.value)}>
          {courses.map((c) => (
            <option key={c.courseId} value={c.courseId}>{c.courseCode} · {c.title}</option>
          ))}
        </select>
      </div>
      <div className="field">
        <label htmlFor="pdf">PDF file (up to {MAX_MB} MB, text-based)</label>
        <input id="pdf" ref={fileRef} type="file" accept="application/pdf,.pdf" onChange={pick} />
      </div>
      <div className="field">
        <label htmlFor="pdf-title">Lesson name (optional)</label>
        <input id="pdf-title" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Defaults to the file name" maxLength={150} />
      </div>
      <button className="btn btn-block" disabled={busy || !file}>{busy ? 'Making your lesson…' : 'Upload lesson'}</button>
    </form>
  );
}
