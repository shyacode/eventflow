import { useState } from 'react';
import Modal from './Modal';

export default function ConfirmDialog({ title, message, confirmLabel = 'Delete', onConfirm, onClose }) {
  const [busy, setBusy] = useState(false);
  const confirm = async () => {
    setBusy(true);
    await onConfirm();
    onClose();
  };
  return (
    <Modal title={title} onClose={onClose} footer={(
      <>
        <button type="button" className="btn btn-outline-primary" onClick={onClose}>Keep</button>
        <button type="button" className="btn btn-primary" onClick={confirm} disabled={busy}>{confirmLabel}</button>
      </>
    )}>
      <p className="m-0">{message}</p>
    </Modal>
  );
}
