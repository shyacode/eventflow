import { useCallback, useEffect, useRef, useState } from 'react';

/** Loads data whenever deps change; stale responses are ignored. */
export function useFetch(fetcher, deps = []) {
  const [state, setState] = useState({ data: null, error: null, loading: true });
  const latest = useRef(0);
  const reload = useCallback(() => {
    const ticket = ++latest.current;
    setState((s) => ({ ...s, loading: true, error: null }));
    return fetcher()
      .then((data) => { if (ticket === latest.current) setState({ data, error: null, loading: false }); })
      .catch((error) => { if (ticket === latest.current) setState({ data: null, error, loading: false }); });
  }, deps); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => { reload(); }, [reload]);
  return { ...state, reload };
}
