import ResourcePage from './ResourcePage';
import FormField, { emailRules, phoneRules, required } from '../components/forms/FormField';
import { attendeeService } from '../services/attendeeService';
import { formatDate } from '../utils';

const config = {
  singular: 'Attendee', plural: 'Attendees', service: attendeeService, eventsTitle: 'Confirmed events',
  columns: [
    { header: 'Name', sortKey: 'name', render: (a) => <strong>{a.name}</strong> },
    { header: 'Email', sortKey: 'email', render: (a) => a.email },
    { header: 'Contact', sortKey: 'contact', render: (a) => a.contact },
    { header: 'Registered events', render: (a) => a.registeredEventCount },
  ],
  details: (a) => [['Email', a.email], ['Contact', a.contact], ['Confirmed events', a.registeredEventCount], ['Added', formatDate(a.createdAt)]],
  defaults: (a) => ({ name: a?.name ?? '', email: a?.email ?? '', contact: a?.contact ?? '' }),
  toBody: (v) => v,
  fields: (f) => (
    <>
      <FormField {...f} label="Name" name="name" rules={required('Name', 100)} />
      <FormField {...f} label="Email" name="email" type="email" rules={emailRules} />
      <FormField {...f} label="Contact" name="contact" type="tel" rules={{ ...phoneRules, required: 'Contact is required' }} />
    </>
  ),
};

export default function Attendees() {
  return <ResourcePage key="Attendees" config={config} />;
}
