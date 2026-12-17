import { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { NAV } from './nav';
import { useTheme } from '../../context/ThemeContext';
import { analyticsService } from '../../services/eventService';
import { API_BASE_URL } from '../../services/api';
import { formatDateTime } from '../../utils';

export default function Topbar({ onMenu }) {
  const { theme, toggle } = useTheme();
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const [term, setTerm] = useState('');
  const [menu, setMenu] = useState(null);
  const [notes, setNotes] = useState(null);
  const ref = useRef(null);
  const searchRef = useRef(null);
  const section = NAV.find((n) => n.to !== '/' && pathname.startsWith(n.to)) || NAV[0];

  useEffect(() => setMenu(null), [pathname]);
  useEffect(() => {
    const outside = (e) => { if (!ref.current?.contains(e.target)) setMenu(null); };
    const shortcut = (e) => {
      if (e.key === '/' && !/INPUT|TEXTAREA|SELECT/.test(document.activeElement?.tagName)) {
        e.preventDefault();
        searchRef.current?.focus();
      }
      if (e.key === 'Escape') setMenu(null);
    };
    document.addEventListener('mousedown', outside);
    document.addEventListener('keydown', shortcut);
    return () => { document.removeEventListener('mousedown', outside); document.removeEventListener('keydown', shortcut); };
  }, []);

  const openNotes = () => {
    if (menu === 'notes') return setMenu(null);
    setMenu('notes');
    setNotes(null);
    analyticsService.getDashboard()
      .then((d) => setNotes([
        ...d.upcomingEvents.slice(0, 3).map((e) => ({ key: `e${e.id}`, to: `/events/${e.id}`, title: e.title, text: formatDateTime(e.eventDate) })),
        ...d.recentRegistrations.slice(0, 3).map((r) => ({ key: `r${r.id}`, to: `/events/${r.eventId}`, title: `${r.attendeeName} · ${r.status.toLowerCase()}`, text: r.eventTitle })),
      ]))
      .catch((error) => setNotes([{ key: 'error', to: '/settings', title: 'Could not load', text: error.message }]));
  };

  const search = (e) => {
    e.preventDefault();
    navigate(term.trim() ? `/events?keyword=${encodeURIComponent(term.trim())}` : '/events');
    setTerm('');
  };

  return (
    <header className="app-topbar">
      <button type="button" className="btn-icon menu-button fs-4" aria-label="Open menu" onClick={onMenu}><i className="bi bi-list" /></button>
      <nav aria-label="Breadcrumb" className="me-auto text-truncate">
        <span className="text-muted d-none d-sm-inline">EventFlow / </span><strong>{section.label}</strong>
      </nav>
      <form onSubmit={search} role="search" className="d-none d-md-block">
        <input ref={searchRef} className="form-control form-control-sm" style={{ width: 240 }} value={term}
          onChange={(e) => setTerm(e.target.value)} placeholder="Search events  ( / )" aria-label="Search events" />
      </form>
      <div className="d-flex align-items-center gap-1" ref={ref}>
        <div className="position-relative">
          <button type="button" className="btn-icon fs-5" aria-label="Notifications" aria-expanded={menu === 'notes'} onClick={openNotes}>
            <i className="bi bi-bell" />
          </button>
          {menu === 'notes' && (
            <div className="dropdown-menu show" style={{ width: 300 }}>
              <h6 className="dropdown-header">Upcoming events and recent sign-ups</h6>
              {notes === null && <span className="dropdown-item-text text-muted">Loading…</span>}
              {notes?.length === 0 && <span className="dropdown-item-text text-muted">Nothing new</span>}
              {notes?.map((n) => (
                <Link key={n.key} to={n.to} className="dropdown-item text-wrap" onClick={() => setMenu(null)}>
                  <div className="fw-semibold">{n.title}</div><small className="text-muted">{n.text}</small>
                </Link>
              ))}
            </div>
          )}
        </div>
        <button type="button" className="btn-icon fs-5" onClick={toggle}
          aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}>
          <i className={`bi ${theme === 'dark' ? 'bi-sun' : 'bi-moon-stars'}`} />
        </button>
        <div className="position-relative">
          <button type="button" className="btn-icon fs-5" aria-label="Profile menu" aria-expanded={menu === 'user'}
            onClick={() => setMenu(menu === 'user' ? null : 'user')}><i className="bi bi-person-circle" /></button>
          {menu === 'user' && (
            <div className="dropdown-menu show" style={{ minWidth: 220 }}>
              <h6 className="dropdown-header">Local administrator<br /><small>No sign-in in this version</small></h6>
              <Link className="dropdown-item" to="/settings" onClick={() => setMenu(null)}>Settings</Link>
              <a className="dropdown-item" href={API_BASE_URL.replace(/\/api\/?$/, '/swagger-ui.html')} target="_blank" rel="noreferrer">API documentation</a>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
