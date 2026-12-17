export default function ErrorMessage({ error, onRetry }) {
  if (!error) return null;
  return (
    <div className="alert alert-danger d-flex justify-content-between align-items-center gap-2 m-3" role="alert">
      <span><i className="bi bi-exclamation-triangle me-2" />{error.message}</span>
      {onRetry && <button type="button" className="btn btn-sm btn-outline-primary" onClick={onRetry}>Retry</button>}
    </div>
  );
}
