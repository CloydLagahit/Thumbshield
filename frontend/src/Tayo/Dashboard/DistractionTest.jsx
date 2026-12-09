// TAYO - Distraction test (used on learner dashboard)
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../common/api.js';

const localIso = (d) => {
  const p = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`;
};

// A browser cannot really block other apps (the Android app will do that). This panel SIMULATES it:
// pretend you opened a distraction app, come back, answer the quick question, and the event is saved
// exactly like the real app would save it, so you can see it in My progress.
export default function DistractionTest({ sessionId, deckId, apps }) {
  const [pool, setPool] = useState(null);       // questions of the session's deck
  const [step, setStep] = useState(null);       // { app, question, openedAt }
  const [outcome, setOutcome] = useState(null); // { correct, answer }
  const [tests, setTests] = useState(0);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([api('GET', '/api/micro-cards'), api('GET', '/api/retrieval-questions')])
      .then(([cards, questions]) => {
        const ids = new Set(cards.filter((c) => !deckId || c.deck?.deckId === deckId).map((c) => c.cardId));
        setPool(questions.filter((q) => ids.has(q.card?.cardId) && q.options));
      })
      .catch((err) => setError(err.message));
  }, [deckId]);

  function leaveApp(app) {
    setError('');
    setOutcome(null);
    if (!pool || pool.length === 0) { setError('This deck has no quiz questions yet. Pick a deck that has questions.'); return; }
    setStep({ app, question: pool[Math.floor(Math.random() * pool.length)], openedAt: Date.now() });
  }

  async function answer(choice) {
    const { app, question, openedAt } = step;
    const correct = choice === question.correctAnswer;
    try {
      await api('POST', '/api/interception-events', {
        session: { sessionId },
        blockedApp: { blockedAppId: app.blockedAppId },
        question: { questionId: question.questionId },
        triggeredAt: localIso(new Date(openedAt)),
        responseTimeMs: Date.now() - openedAt,
        isCorrect: correct,
        outcome: correct ? 'ALLOWED_ACCESS' : 'RETURNED_TO_LESSON',
      });
      setTests((n) => n + 1);
      setOutcome({ correct, answer: question.correctAnswer, picked: choice });
    } catch (err) {
      setError(err.message);
    }
  }

  let options = [];
  if (step) { try { options = JSON.parse(step.question.options); } catch { options = []; } }

  return (
    <section className="card" style={{ marginTop: 16 }}>
      <span className="eyebrow">Test your distraction apps</span>
      <p className="muted" style={{ margin: '6px 0 12px' }}>
        Pretend you opened one of these apps and came back. You get a quick question first, and the result is saved.
      </p>
      {error && <div className="msg err" role="alert">{error}</div>}

      {!step && (
        <div className="picker">
          {apps.length === 0 && <p className="muted">Select at least one distraction app first (Choose apps).</p>}
          {apps.map((a) => (
            <button key={a.blockedAppId} className="pick" onClick={() => leaveApp(a)}>
              <span>I opened {a.appLabel}</span><span className="tag">Test</span>
            </button>
          ))}
        </div>
      )}

      {step && (
        <div aria-live="polite">
          <p className="muted" style={{ fontSize: 13 }}>You left to open {step.app.appLabel}. Welcome back! Answer to continue.</p>
          <p style={{ margin: '8px 0' }}>{step.question.prompt}</p>
          <div className="options">
            {options.map((o) => {
              const state = !outcome ? '' : o === step.question.correctAnswer ? 'right' : o === outcome.picked ? 'wrong' : '';
              return <button key={o} className={`opt ${state}`} disabled={Boolean(outcome)} onClick={() => answer(o)}>{o}</button>;
            })}
          </div>
          {outcome && (
            <>
              <div className={`msg ${outcome.correct ? 'ok' : 'err'}`} role="status">
                {outcome.correct ? 'Correct. Access allowed this time.' : `Not quite (answer: ${outcome.answer}). Back to your lesson!`}
              </div>
              <div className="btn-row">
                <button className="btn btn-outline" onClick={() => { setStep(null); setOutcome(null); }}>Test another app</button>
                {outcome.correct ? <span /> : <Link className="btn" to="/lesson">Back to lesson</Link>}
              </div>
            </>
          )}
        </div>
      )}
      {tests > 0 && <p className="muted" style={{ fontSize: 13, marginTop: 12 }}>{tests} test event(s) saved. See them under My progress (exit attempts).</p>}
    </section>
  );
}
