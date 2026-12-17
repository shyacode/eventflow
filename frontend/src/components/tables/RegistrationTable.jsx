import { useState } from 'react';
import { Link } from 'react-router-dom';
import DataTable from './DataTable';
import RowActions from './RowActions';
import StatusBadge from '../common/StatusBadge';
import ConfirmDialog from '../common/ConfirmDialog';
import { useToast } from '../../context/ToastContext';
import { registrationService } from '../../services/registrationService';
import { formatDateTime } from '../../utils';

export default function RegistrationTable({ rows, loading, showEvent = true, sort, onSort, onChanged }) {
  const toast = useToast();
  const [dialog, setDialog] = useState(null);

  const run = async (action, id, message) => {
    try {
      await action(id);
      toast.success(message);
      onChanged();
    } catch (e) {
      toast.error(e.message);
    }
  };

  const columns = [
    ...(showEvent ? [{ header: 'Event', render: (r) => <Link to={`/events/${r.eventId}`}>{r.eventTitle}</Link> }] : []),
    { header: 'Attendee', render: (r) => r.attendeeName },
    { header: 'Email', render: (r) => r.attendeeEmail },
    { header: 'Registered on', sortKey: 'registeredAt', render: (r) => formatDateTime(r.registeredAt) },
    { header: 'Status', sortKey: 'status', render: (r) => <StatusBadge status={r.status} /> },
    { header: 'Actions', render: (r) => (
      <RowActions actions={[
        { label: `Cancel registration of ${r.attendeeName}`, icon: 'bi-x-circle', hidden: r.status === 'CANCELLED', onClick: () => setDialog({ type: 'cancel', row: r }) },
        { label: `Delete registration of ${r.attendeeName}`, icon: 'bi-trash', hidden: r.status !== 'CANCELLED', onClick: () => setDialog({ type: 'delete', row: r }) },
      ]} />
    ) },
  ];

  return (
    <>
      <DataTable columns={columns} rows={rows} loading={loading} sort={sort} onSort={onSort} emptyTitle="No registrations found" />
      {dialog && (
        <ConfirmDialog
          title={dialog.type === 'cancel' ? 'Cancel registration' : 'Delete registration'}
          confirmLabel={dialog.type === 'cancel' ? 'Cancel registration' : 'Delete'}
          message={`${dialog.type === 'cancel' ? 'Cancel' : 'Permanently delete'} the registration of ${dialog.row.attendeeName} for “${dialog.row.eventTitle}”?`}
          onClose={() => setDialog(null)}
          onConfirm={() => (dialog.type === 'cancel'
            ? run(registrationService.cancel, dialog.row.id, 'Registration cancelled')
            : run(registrationService.remove, dialog.row.id, 'Registration deleted'))}
        />
      )}
    </>
  );
}
