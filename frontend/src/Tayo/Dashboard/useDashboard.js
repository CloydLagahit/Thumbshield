// TAYO - Dashboard data hook
//useDashboard.js loads one API path and returns
import { useEffect, useState } from 'react';
import { api } from '../../common/api.js';

// Loads one dashboard endpoint and reports loading / error, so pages stay short.
export default function useDashboard(path) {
  const [state, setState] = useState({ data: null, error: '', loading: true });
  const [tick, setTick] = useState(0);
  useEffect(() => {
    let cancelled = false;
    setState((s) => ({ ...s, loading: true }));
    api('GET', path)
      .then((data) => !cancelled && setState({ data, error: '', loading: false }))
      .catch((err) => !cancelled && setState({ data: null, error: err.message, loading: false }));
    return () => { cancelled = true; };
  }, [path, tick]);
  return { ...state, reload: () => setTick((t) => t + 1) };
}
