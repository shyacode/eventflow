export default function ToastNotification({ toasts, onDismiss }) {
  return (
    <div className="toast-container position-fixed bottom-0 end-0 p-3" style={{ zIndex: 1100 }} aria-live="polite">
      {toasts.map((t) => (
        <div key={t.id} className={`toast show ${t.type === 'error' ? 'toast-error' : ''}`} role="status">
          <div className="toast-body d-flex gap-2 align-items-start">
            <i className={`bi ${t.type === 'error' ? 'bi-exclamation-octagon' : 'bi-check-circle'}`} />
            <span className="flex-grow-1">{t.message}</span>
            <button type="button" className="btn-close" aria-label="Dismiss" onClick={() => onDismiss(t.id)} />
          </div>
        </div>
      ))}
    </div>
  );
}
