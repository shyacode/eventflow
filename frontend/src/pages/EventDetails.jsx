import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import PageHeader from '../components/common/PageHeader';
import LoadingSpinner from '../components/common/LoadingSpinner';
import ErrorMessage from '../components/common/ErrorMessage';
import StatusBadge from '../components/common/StatusBadge';
import Pagination from '../components/common/Pagination';
import ConfirmDialog from '../components/common/ConfirmDialog';
import EventForm from '../components/forms/EventForm';
import RegistrationForm from '../components/forms/RegistrationForm';
import RegistrationTable from '../components/tables/RegistrationTable';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../context/ToastContext';
import { eventService } from '../services/eventService';
import { registrationService } from '../services/registrationService';
import { acceptsRegistrations, formatDateTime } from '../utils';

function Info({ title, rows }) {
  return (
    <section className="card h-100"><div className="card-body">
      <h2 className="section-title">{title}</h2>
      {rows.map(([label, value]) => <div key={label} className="mb-1"><span className="text-muted">{label}: </span>{value || '—'}</div>)}
    </div></section>
  );
}

export default function EventDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const toast = useToast();
  const [page, setPage] = useState(0);
  const [dialog, setDialog] = useState(null);
  const event = useFetch(() => eventService.getById(id), [id]);
  const list = useFetch(() => registrationService.getByEvent(id, { page, size: 10 }), [id, page]);
  const refresh = () => { event.reload(); list.reload(); };

  if (event.error) return <><ErrorMessage error={event.error} onRetry={event.reload} /><Link to="/events">Back to events</Link></>;
  const e = event.data;
  if (!e) return <LoadingSpinner />;
  const percent = Math.min(100, Math.round((e.registrationCount / e.registrationLimit) * 100));

  const remove = async () => {
    try {
      await eventService.remove(e.id);
      toast.success('Event deleted');
      navigate('/events');
    } catch (error) {
      toast.error(error.message);
    }
  };

  return (
    <>
      <Link to="/events"><i className="bi bi-arrow-left me-1" />All events</Link>
      <PageHeader title={e.title} subtitle={`${e.category} · ${formatDateTime(e.eventDate)}`}>
        <StatusBadge status={e.status} />
        <button type="button" className="btn btn-outline-primary" onClick={() => setDialog('edit')}>Edit</button>
        <button type="button" className="btn btn-outline-primary" onClick={() => setDialog('delete')}>Delete</button>
      </PageHeader>
      <div className="card tinted mb-3"><div className="card-body">{e.description || 'No description.'}</div></div>
      <div className="row g-3 mb-3">
        <div className="col-lg-4"><Info title="Venue" rows={[['Name', e.venue.name], ['Location', e.venue.location], ['Capacity', e.venue.capacity], ['About', e.venue.description]]} /></div>
        <div className="col-lg-4"><Info title="Organizer" rows={[['Name', e.organizer.name], ['Organization', e.organizer.organization], ['Email', e.organizer.email], ['Phone', e.organizer.phone]]} /></div>
        <div className="col-lg-4">
          <section className="card h-100"><div className="card-body">
            <h2 className="section-title">Registration capacity</h2>
            <div className="stat-value">{e.registrationCount} / {e.registrationLimit}</div>
            <div className="progress my-2" role="progressbar" aria-label="Seats filled" aria-valuenow={percent} aria-valuemin={0} aria-valuemax={100}>
              <div className="progress-bar" style={{ width: `${percent}%` }} />
            </div>
            <div className="text-muted">{percent}% filled · {e.registrationLimit - e.registrationCount} seats left · {e.waitlistCount} waitlisted</div>
          </div></section>
        </div>
      </div>
      <section className="card">
        <div className="p-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
          <h2 className="section-title m-0">Attendee list</h2>
          {acceptsRegistrations(e.status)
            ? <button type="button" className="btn btn-primary" onClick={() => setDialog('register')}>Register attendee</button>
            : <span className="text-muted">Registrations are closed for this event.</span>}
        </div>
        <ErrorMessage error={list.error} onRetry={list.reload} />
        {!list.error && <RegistrationTable rows={list.data?.content} loading={list.loading} showEvent={false} onChanged={refresh} />}
        {list.data && <Pagination {...list.data} onChange={setPage} />}
      </section>

      {dialog === 'edit' && <EventForm event={e} onClose={() => setDialog(null)} onSaved={() => { toast.success('Event updated'); setDialog(null); refresh(); }} />}
      {dialog === 'register' && (
        <RegistrationForm eventId={e.id} onClose={() => setDialog(null)} onSaved={(r) => {
          toast.success(r.status === 'WAITLISTED' ? 'Event is full: added to the waitlist' : 'Registration confirmed');
          setDialog(null);
          refresh();
        }} />
      )}
      {dialog === 'delete' && (
        <ConfirmDialog title="Delete event" onClose={() => setDialog(null)} onConfirm={remove}
          message={`Delete “${e.title}”? Events with active registrations cannot be deleted.`} />
      )}
    </>
  );
}
