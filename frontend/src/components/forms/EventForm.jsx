import ModalForm from '../common/ModalForm';
import LoadingSpinner from '../common/LoadingSpinner';
import Modal from '../common/Modal';
import ErrorMessage from '../common/ErrorMessage';
import FormField, { positiveInt, required } from './FormField';
import { useFetch } from '../../hooks/useFetch';
import { eventService } from '../../services/eventService';
import { organizerService } from '../../services/organizerService';
import { venueService } from '../../services/venueService';
import { EVENT_STATUSES, titleCase } from '../../utils';

export default function EventForm({ event, onSaved, onClose }) {
  const title = event ? 'Edit event' : 'Create event';
  const { data, error, loading } = useFetch(() => Promise.all([organizerService.getAll(), venueService.getAll()]));

  if (loading || error) {
    return <Modal title={title} onClose={onClose}>{loading ? <LoadingSpinner /> : <ErrorMessage error={error} />}</Modal>;
  }
  const [organizers, venues] = data;
  if (!organizers.length || !venues.length) {
    return <Modal title={title} onClose={onClose}><p className="m-0">Add at least one organizer and one venue before creating an event.</p></Modal>;
  }

  const defaults = {
    title: event?.title ?? '', description: event?.description ?? '',
    eventDate: event?.eventDate?.slice(0, 16) ?? '', category: event?.category ?? '',
    status: event?.status ?? 'UPCOMING', registrationLimit: event?.registrationLimit ?? '',
    organizerId: event?.organizer.id ?? '', venueId: event?.venue.id ?? '',
  };

  const save = async (v) => {
    const body = {
      ...v,
      eventDate: v.eventDate.length === 16 ? `${v.eventDate}:00` : v.eventDate,
      registrationLimit: Number(v.registrationLimit),
      organizerId: Number(v.organizerId),
      venueId: Number(v.venueId),
    };
    const saved = event ? await eventService.update(event.id, body) : await eventService.create(body);
    onSaved(saved);
  };

  const choose = (text) => ({ value: '', label: `Select ${text}` });

  return (
    <ModalForm title={title} defaultValues={defaults} onSubmit={save} onClose={onClose}>
      {(f) => (
        <>
          <FormField {...f} label="Title" name="title" col="col-12" rules={required('Title', 150)} />
          <FormField {...f} label="Description" name="description" type="textarea" col="col-12"
            rules={{ maxLength: { value: 2000, message: 'At most 2000 characters' } }} />
          <FormField {...f} label="Date and time" name="eventDate" type="datetime-local" rules={{ required: 'Date and time is required' }} />
          <FormField {...f} label="Category" name="category" rules={required('Category', 60)} />
          <FormField {...f} label="Organizer" name="organizerId" type="select" rules={{ required: 'Organizer is required' }}
            options={[choose('an organizer'), ...organizers.map((o) => ({ value: o.id, label: `${o.name} (${o.organization})` }))]} />
          <FormField {...f} label="Venue" name="venueId" type="select" rules={{ required: 'Venue is required' }}
            options={[choose('a venue'), ...venues.map((v) => ({ value: v.id, label: `${v.name}, ${v.location} (capacity ${v.capacity})` }))]} />
          <FormField {...f} label="Registration limit" name="registrationLimit" type="number" min={1} rules={positiveInt('Registration limit')} />
          <FormField {...f} label="Status" name="status" type="select"
            options={EVENT_STATUSES.map((s) => ({ value: s, label: titleCase(s) }))} />
        </>
      )}
    </ModalForm>
  );
}
