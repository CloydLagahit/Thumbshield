import { useEffect, useState } from 'react';
import Icon from './Icons.jsx';

const read = () => { try { return localStorage.getItem('thumbshield-theme') || 'dark'; } catch { return 'dark'; } };

export default function ThemeToggle({ compact = false }) {
  const [theme, setTheme] = useState(read);

  // Put the theme on <html> so the CSS variables switch for the whole app.
  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    document.querySelector('meta[name="theme-color"]')?.setAttribute('content', theme === 'dark' ? '#0f1c19' : '#eef5f2');
    try { localStorage.setItem('thumbshield-theme', theme); } catch { /* ignore */ }
  }, [theme]);

  const next = theme === 'dark' ? 'light' : 'dark';
  return (
    <button type="button" className="btn btn-outline theme-btn" onClick={() => setTheme(next)} aria-label={`Switch to ${next} mode`}>
      <Icon name={theme === 'dark' ? 'sun' : 'moon'} />
      {!compact && <span>{theme === 'dark' ? 'Light mode' : 'Dark mode'}</span>}
    </button>
  );
}
