import ResourcePage from './ResourcePage';
import FormField, { emailRules, phoneRules, required } from '../components/forms/FormField';
import { organizerService } from '../services/organizerService';
import { formatDate } from '../utils';

const config = {
  singular: 'Organizer', plural: 'Organizers', service: organizerService, eventsTitle: 'Organized events',
  columns: [
    { header: 'Name', sortKey: 'name', render: (o) => <strong>{o.name}</strong> },
    { header: 'Email', sortKey: 'email', render: (o) => o.email },
    { header: 'Organization', sortKey: 'organization', render: (o) => o.organization },
    { header: 'Phone', render: (o) => o.phone || '—' },
    { header: 'Events', render: (o) => o.eventCount },
  ],
  details: (o) => [['Email', o.email], ['Organization', o.organization], ['Phone', o.phone], ['Added', formatDate(o.createdAt)]],
  defaults: (o) => ({ name: o?.name ?? '', email: o?.email ?? '', organization: o?.organization ?? '', phone: o?.phone ?? '' }),
  toBody: (v) => v,
  fields: (f) => (
    <>
      <FormField {...f} label="Name" name="name" rules={required('Name', 100)} />
      <FormField {...f} label="Email" name="email" type="email" rules={emailRules} />
      <FormField {...f} label="Organization" name="organization" rules={required('Organization', 150)} />
      <FormField {...f} label="Phone" name="phone" type="tel" rules={phoneRules} />
    </>
  ),
};

export default function Organizers() {
  return <ResourcePage key="Organizers" config={config} />;
}
