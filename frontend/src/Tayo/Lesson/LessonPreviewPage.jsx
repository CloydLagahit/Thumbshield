// TAYO - Educator lesson preview: shows the cards + quiz question made from one uploaded lesson.
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../../common/api.js';

const parseOptions = (q) => { try { return JSON.parse(q.options); } catch { return []; } };

// The address is /educator/lessons/:deckId, so useParams gives us the deckId from the address bar.
export default function LessonPreviewPage() {
  const { deckId } = useParams();
  const [cards, setCards] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    let ignore = false;                                  // if the address changes, ignore the old answer
    setCards(null);
    Promise.all([api('GET', '/api/micro-cards'), api('GET', '/api/retrieval-questions')])
      .then(([allCards, allQuestions]) => {
        if (ignore) return;
        setCards(allCards.filter((c) => String(c.deck?.deckId) === deckId).sort((a, b) => (a.position ?? 0) - (b.position ?? 0)));
        setQuestions(allQuestions);
      })
      .catch((err) => !ignore && setError(err.message));
    return () => { ignore = true; };
  }, [deckId]);

  if (error) return <div className="msg err" role="alert">{error}</div>;
  if (!cards) return <p className="center-note">Loading…</p>;
  if (cards.length === 0) {
    return (
      <div className="stack">
        <p className="center-note">That lesson was not found.</p>
        <Link className="btn btn-block" to="/educator/upload">Back to upload lessons</Link>
      </div>
    );
  }

  return (
    <div className="stack" style={{ maxWidth: 680, margin: '0 auto' }}>
      <div>
        <span className="eyebrow">Lesson preview</span>
        <h1 className="hero" style={{ fontSize: 'clamp(26px,5vw,36px)' }}>{cards[0].deck.title}</h1>
        <p className="sub">{cards.length} cards. This is what your students will study.</p>
      </div>

      {cards.map((card, i) => {
        const q = questions.find((x) => x.card?.cardId === card.cardId);
        return (
          <section className="card lesson-card" key={card.cardId}>
            <span className="eyebrow">Card {i + 1} of {cards.length}</span>
            <h2>{card.title}</h2>
            <p className="body">{card.bodyText}</p>
            {q && (
              <div style={{ marginTop: 14 }}>
                <span className="eyebrow" style={{ color: 'var(--muted)' }}>Quiz question</span>
                <p style={{ marginTop: 4 }}>{q.prompt}</p>
                <ul className="muted" style={{ margin: '6px 0 0', paddingLeft: 20 }}>
                  {parseOptions(q).map((o) => (
                    <li key={o}>{o}{o === q.correctAnswer ? ' (correct answer)' : ''}</li>
                  ))}
                </ul>
              </div>
            )}
          </section>
        );
      })}

      <Link className="btn btn-block" to="/educator/upload">Back to upload lessons</Link>
    </div>
  );
}
