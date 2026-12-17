import { NavLink } from 'react-router-dom';
import { NAV } from './nav';

export default function Sidebar({ open, onClose }) {
  return (
    <>
      <aside className={`app-sidebar ${open ? 'open' : ''}`}>
        <div className="brand"><i className="bi bi-calendar2-heart" /> EventFlow</div>
        <nav className="nav flex-column" aria-label="Main">
          {NAV.map((n) => (
            <NavLink key={n.to} to={n.to} end={n.to === '/'} className="nav-link" onClick={onClose}>
              <i className={`bi ${n.icon}`} />{n.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      {open && <div className="sidebar-backdrop" onClick={onClose} aria-hidden="true" />}
    </>
  );
}
