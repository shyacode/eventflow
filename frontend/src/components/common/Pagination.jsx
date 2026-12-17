export default function Pagination({ page, totalPages, totalElements, onChange }) {
  if (!totalElements) return null;
  const start = Math.max(0, Math.min(page - 2, totalPages - 5));
  const numbers = Array.from({ length: Math.min(5, totalPages) }, (_, i) => start + i);
  const item = (label, target, disabled, active = false) => (
    <li key={label} className={`page-item ${disabled ? 'disabled' : ''} ${active ? 'active' : ''}`}>
      <button type="button" className="page-link" disabled={disabled} onClick={() => onChange(target)}
        aria-current={active ? 'page' : undefined}>{label}</button>
    </li>
  );
  return (
    <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 p-3">
      <span className="text-muted">{totalElements} record{totalElements === 1 ? '' : 's'}</span>
      <ul className="pagination pagination-sm m-0">
        {item('Previous', page - 1, page === 0)}
        {numbers.map((n) => item(String(n + 1), n, false, n === page))}
        {item('Next', page + 1, page >= totalPages - 1)}
      </ul>
    </div>
  );
}
