/** actions: [{ label, icon, onClick, hidden }] */
export default function RowActions({ actions }) {
  return (
    <div className="d-flex gap-1">
      {actions.filter((a) => !a.hidden).map((a) => (
        <button key={a.label} type="button" className="btn-icon" title={a.label} aria-label={a.label} onClick={a.onClick}>
          <i className={`bi ${a.icon}`} />
        </button>
      ))}
    </div>
  );
}
