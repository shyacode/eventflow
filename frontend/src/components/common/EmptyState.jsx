export default function EmptyState({ icon = 'bi-inbox', title = 'Nothing here yet', children }) {
  return (
    <div className="text-center py-4 px-3 text-muted">
      <i className={`bi ${icon} fs-2 d-block mb-2`} />
      <div className="fw-semibold">{title}</div>
      {children}
    </div>
  );
}
