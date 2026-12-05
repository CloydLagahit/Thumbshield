// One small wrapper around fetch(). Every page talks to the backend through this file.
const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const KEY = 'thumbshield-auth';

export function loadAuth() {
  try { return JSON.parse(localStorage.getItem(KEY) || 'null'); } catch { return null; }
}
export function saveAuth(auth) {
  try { auth ? localStorage.setItem(KEY, JSON.stringify(auth)) : localStorage.removeItem(KEY); } catch { /* storage blocked */ }
}

let onUnauthorized = () => {};
export function setUnauthorizedHandler(fn) { onUnauthorized = fn; }

export async function api(method, path, body) {
  const headers = {};
  // A FormData body (file upload) must NOT get a Content-Type: the browser adds it, with the boundary.
  const isForm = body instanceof FormData;
  if (body !== undefined && !isForm) headers['Content-Type'] = 'application/json';
  const auth = loadAuth();
  if (auth?.token) headers.Authorization = `Bearer ${auth.token}`;

  let res;
  try {
    res = await fetch(BASE + path, { method, headers, body: body === undefined ? undefined : isForm ? body : JSON.stringify(body) });
  } catch {
    throw new Error('Cannot reach the server. Is the backend running?');
  }
  const text = await res.text();
  let data = null;
  if (text) { try { data = JSON.parse(text); } catch { data = text; } }

  if (!res.ok) {
    if (res.status === 401 && auth) onUnauthorized();
    const fieldErrors = data?.errors ? Object.values(data.errors).join(' ') : '';
    throw new Error(fieldErrors || data?.message || `Request failed (${res.status})`);
  }
  return data;
}
