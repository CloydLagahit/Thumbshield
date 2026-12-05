// TAYO - Lesson page (cards + quiz)
import { useEffect, useMemo, useState } from 'react';
import { api } from '../../common/api.js';
import { useAuth } from '../../Lagahit/AuthContext.jsx';
import useDashboard from '../Dashboard/useDashboard.js';

const QUIZ_SIZE = 5;

const parseOptions = (q) => { try { return JSON.parse(q.options); } catch { return []; } };
// Fisher-Yates shuffle (returns a new array).
function shuffle(list) {
  const a = [...list];
  for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; }
  return a;
}

// 1) tick the lessons (decks) your teachers uploaded  2) read their cards, or press START QUIZ for a short quiz.
export default function LessonPage() {
  const { user } = useAuth();
  const storeKey = `thumbshield-lessons-${user.userId}`;
  const { data, error: dashError } = useDashboard('/api/dashboard/learner');
  const [cards, setCards] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [selected, setSelected] = useState(null);    // array of deckIds, or null until loaded
  const [mode, setMode] = useState('read');          // 'read' | 'quiz'
  const [index, setIndex] = useState(0);
  const [answer, setAnswer] = useState(null);
  const [quiz, setQuiz] = useState(null);            // { items, i, score, picked }
  const [error, setError] = useState('');

  const courses = data?.courses ?? [];
  const allDecks = useMemo(() => courses.flatMap((c) => c.decks.map((d) => ({ ...d, courseTitle: c.title }))), [data]);

  useEffect(() => {
    Promise.all([api('GET', '/api/micro-cards'), api('GET', '/api/retrieval-questions')])
      .then(([c, q]) => { setCards(c); setQuestions(q); })
      .catch((err) => setError(err.message));
  }, []);

  // Once decks are known: use the saved ticks, or tick everything the first time.
  useEffect(() => {
    if (!data || selected !== null) return;
    let saved = null;
    try { saved = JSON.parse(localStorage.getItem(storeKey) || 'null'); } catch { /* ignore */ }
    const valid = Array.isArray(saved) ? saved.filter((id) => allDecks.some((d) => d.deckId === id)) : allDecks.map((d) => d.deckId);
    setSelected(valid);
  }, [data, selected, allDecks, storeKey]);

  function changeSelection(next) {
    setSelected(next);
    setIndex(0); setAnswer(null); setQuiz(null);
    try { localStorage.setItem(storeKey, JSON.stringify(next)); } catch { /* ignore */ }
  }
  const toggleDeck = (id) => changeSelection(selected.includes(id) ? selected.filter((x) => x !== id) : [...selected, id]);

  const deckOrder = allDecks.map((d) => d.deckId);
  const pickedCards = useMemo(() => {
    if (!cards || !selected) return [];
    return cards
      .filter((c) => selected.includes(c.deck?.deckId))
      .sort((a, b) => deckOrder.indexOf(a.deck.deckId) - deckOrder.indexOf(b.deck.deckId) || (a.position ?? 0) - (b.position ?? 0));
  }, [cards, selected, allDecks]);
  const pickedQuestions = useMemo(() => {
    const ids = new Set(pickedCards.map((c) => c.cardId));
    return questions.filter((q) => ids.has(q.card?.cardId) && parseOptions(q).length > 1);
  }, [pickedCards, questions]);

  function startQuiz() {
    if (pickedQuestions.length === 0) { setQuiz(null); return; }   // nothing to ask yet
    setQuiz({ items: shuffle(pickedQuestions).slice(0, QUIZ_SIZE), i: 0, score: 0, picked: null });
  }
  function answerQuiz(choice) {
    const q = quiz.items[quiz.i];
    setQuiz({ ...quiz, picked: choice, score: quiz.score + (choice === q.correctAnswer ? 1 : 0) });
  }

  if (dashError || error) return <div className="msg err" role="alert">{dashError || error}</div>;
  if (!data || !cards || selected === null) return <p className="center-note">Loading…</p>;
  if (allDecks.length === 0) return <p className="center-note">No lessons yet. Join a course on the Courses page to see your teacher's lessons here.</p>;

  const card = pickedCards[index];
  const cardQuestion = card && questions.find((q) => q.card?.cardId === card.cardId && parseOptions(q).length > 1);
  const cardOptions = cardQuestion ? parseOptions(cardQuestion) : [];
  const finished = quiz && quiz.i >= quiz.items.length;

  return (
    <div className="stack" style={{ maxWidth: 680, margin: '0 auto' }}>
      <div>
        <span className="eyebrow">My lesson</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>Build your reviewer</h1>
      </div>

      <section className="card">
        <span className="eyebrow">1. Tick the lessons to take</span>
        <div className="btn-row" style={{ margin: '10px 0' }}>
          <button className="btn btn-soft" onClick={() => changeSelection(allDecks.map((d) => d.deckId))}>Select all</button>
          <button className="btn btn-soft" onClick={() => changeSelection([])}>Clear</button>
        </div>
        <div className="list">
          {courses.map((c) => (
            <div key={c.courseId}>
              <div className="muted" style={{ fontSize: 13, margin: '6px 0' }}>{c.courseCode} · {c.title}</div>
              {c.decks.map((d) => (
                <label className="check-row" key={d.deckId}>
                  <input type="checkbox" checked={selected.includes(d.deckId)} onChange={() => toggleDeck(d.deckId)} />
                  <span>{d.title}</span>
                  <span className="muted">{d.cardCount} cards</span>
                </label>
              ))}
              {c.decks.length === 0 && <p className="muted" style={{ fontSize: 14 }}>No decks in this course yet.</p>}
            </div>
          ))}
        </div>
      </section>

      <section className="card">
        <span className="eyebrow">2. Study</span>
        <div className="btn-row" style={{ margin: '10px 0 4px' }}>
          <button className={mode === 'read' ? 'btn' : 'btn btn-soft'} onClick={() => setMode('read')}>Read cards</button>
          <button className={mode === 'quiz' ? 'btn' : 'btn btn-soft'} onClick={() => { setMode('quiz'); startQuiz(); }}>START QUIZ</button>
        </div>
        {selected.length === 0 && <p className="muted" style={{ marginTop: 12 }}>Tick at least one lesson above.</p>}

        {selected.length > 0 && mode === 'read' && (
          !card ? <p className="muted" style={{ marginTop: 12 }}>The ticked lessons have no cards yet.</p> : (
            <div className="lesson-card" style={{ marginTop: 14 }}>
              <span className="eyebrow">Card {index + 1} of {pickedCards.length}</span>
              <h2>{card.title}</h2>
              <p className="body">{card.bodyText}</p>
              {cardQuestion && (
                <div style={{ marginTop: 18 }}>
                  <span className="eyebrow" style={{ color: 'var(--muted)' }}>Quick check</span>
                  <p style={{ marginTop: 4 }}>{cardQuestion.prompt}</p>
                  <div className="options">
                    {cardOptions.map((o) => {
                      const state = answer === null ? '' : o === cardQuestion.correctAnswer ? 'right' : o === answer ? 'wrong' : '';
                      return <button key={o} className={`opt ${state}`} disabled={answer !== null} onClick={() => setAnswer(o)}>{o}</button>;
                    })}
                  </div>
                  {answer !== null && (
                    <div className={`msg ${answer === cardQuestion.correctAnswer ? 'ok' : 'err'}`} role="status">
                      {answer === cardQuestion.correctAnswer ? 'Correct!' : `Not quite. The answer is ${cardQuestion.correctAnswer}.`}
                    </div>
                  )}
                </div>
              )}
              <div className="btn-row" style={{ marginTop: 14 }}>
                <button className="btn btn-outline" disabled={index === 0} onClick={() => { setIndex(index - 1); setAnswer(null); }}>Back</button>
                <button className="btn" disabled={index === pickedCards.length - 1} onClick={() => { setIndex(index + 1); setAnswer(null); }}>Next</button>
              </div>
            </div>
          )
        )}

        {selected.length > 0 && mode === 'quiz' && (
          pickedQuestions.length === 0 ? <p className="muted" style={{ marginTop: 12 }}>The ticked lessons have no quiz questions yet.</p> :
          !quiz ? (
            <div style={{ marginTop: 14 }}>
              <p className="muted" style={{ marginBottom: 12 }}>
                {Math.min(QUIZ_SIZE, pickedQuestions.length)} random questions from your ticked lessons ({pickedQuestions.length} available).
              </p>
              <button className="btn btn-block" onClick={startQuiz}>START QUIZ</button>
            </div>
          ) : finished ? (
            <div style={{ marginTop: 14, textAlign: 'center' }}>
              <div className="quiz-score">{quiz.score} / {quiz.items.length}</div>
              <p className="muted" style={{ margin: '4px 0 14px' }}>{quiz.score === quiz.items.length ? 'Perfect!' : 'Keep reviewing and try again.'}</p>
              <div className="btn-row">
                <button className="btn" onClick={startQuiz}>Try again</button>
                <button className="btn btn-soft" onClick={() => { setMode('read'); setQuiz(null); }}>Read cards</button>
              </div>
            </div>
          ) : (() => {
            const q = quiz.items[quiz.i];
            return (
              <div style={{ marginTop: 14 }}>
                <span className="eyebrow">Question {quiz.i + 1} of {quiz.items.length}</span>
                <p style={{ margin: '6px 0' }}>{q.prompt}</p>
                <div className="options">
                  {parseOptions(q).map((o) => {
                    const state = quiz.picked === null ? '' : o === q.correctAnswer ? 'right' : o === quiz.picked ? 'wrong' : '';
                    return <button key={o} className={`opt ${state}`} disabled={quiz.picked !== null} onClick={() => answerQuiz(o)}>{o}</button>;
                  })}
                </div>
                {quiz.picked !== null && (
                  <>
                    <div className={`msg ${quiz.picked === q.correctAnswer ? 'ok' : 'err'}`} role="status">
                      {quiz.picked === q.correctAnswer ? 'Correct!' : `Not quite. The answer is ${q.correctAnswer}.`}
                    </div>
                    <button className="btn btn-block" onClick={() => setQuiz({ ...quiz, i: quiz.i + 1, picked: null })}>
                      {quiz.i + 1 === quiz.items.length ? 'See my score' : 'Next question'}
                    </button>
                  </>
                )}
              </div>
            );
          })()
        )}
      </section>
    </div>
  );
}
