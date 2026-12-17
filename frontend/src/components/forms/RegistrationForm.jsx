import ModalForm from '../common/ModalForm';
import Modal from '../common/Modal';
import LoadingSpinner from '../common/LoadingSpinner';
import ErrorMessage from '../common/ErrorMessage';
import FormField from './FormField';
import { useFetch } from '../../hooks/useFetch';
import { eventService } from '../../services/eventService';
import { attendeeService } from '../../services/attendeeService';
import { registrationService } from '../../services/registrationService';
import { acceptsRegistrations, formatDate } from '../../utils';

export default function RegistrationForm({ eventId, onSaved, onClose }) {
  const { data, error, loading } = useFetch(() => Promise.all([eventService.getAll(), attendeeService.getAll()]));
  const title = 'New registration';
  if (loading || error) {
    return <Modal title={title} onClose={onClose}>{loading ? <LoadingSpinner /> : <ErrorMessage error={error} />}</Modal>;
  }
  const [events, attendees] = data;
  const open = events.filter((e) => acceptsRegistrations(e.status));
  if (!open.length || !attendees.length) {
    return <Modal title={title} onClose={onClose}><p className="m-0">You need an upcoming or ongoing event and at least one attendee.</p></Modal>;
  }
  const save = async (v) => onSaved(await registrationService.register(Number(v.eventId), Number(v.attendeeId)));
  return (
    <ModalForm title={title} submitLabel="Register" onClose={onClose} onSubmit={save}
      defaultValues={{ eventId: eventId ?? '', attendeeId: '' }}>
      {(f) => (
        <>
          <FormField {...f} label="Event" name="eventId" type="select" col="col-12" rules={{ required: 'Event is required' }}
            options={[{ value: '', label: 'Select an event' }, ...open.map((e) => ({
              value: e.id,
              label: `${e.title} (${formatDate(e.eventDate)}, ${e.registrationCount}/${e.registrationLimit}${e.registrationCount >= e.registrationLimit ? ', waitlist' : ''})`,
            }))]} />
          <FormField {...f} label="Attendee" name="attendeeId" type="select" col="col-12" rules={{ required: 'Attendee is required' }}
            options={[{ value: '', label: 'Select an attendee' }, ...attendees.map((a) => ({ value: a.id, label: `${a.name} (${a.email})` }))]} />
        </>
      )}
    </ModalForm>
  );
}
