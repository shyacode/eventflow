export default function LoadingSpinner({ label = 'Loading' }) {
  return (
    <div className="text-center py-5" role="status">
      <div className="spinner-border" aria-hidden="true" />
      <div className="text-muted mt-2">{label}…</div>
    </div>
  );
}
