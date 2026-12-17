import ResourcePage from './ResourcePage';
import FormField, { positiveInt, required } from '../components/forms/FormField';
import { venueService } from '../services/venueService';
import { formatDate } from '../utils';

const config = {
  singular: 'Venue', plural: 'Venues', service: venueService, eventsTitle: 'Events at this venue',
  columns: [
    { header: 'Venue', sortKey: 'name', render: (v) => <strong>{v.name}</strong> },
    { header: 'Location', sortKey: 'location', render: (v) => v.location },
    { header: 'Capacity', sortKey: 'capacity', render: (v) => v.capacity },
    { header: 'Events', render: (v) => v.eventCount },
  ],
  details: (v) => [['Location', v.location], ['Capacity', v.capacity], ['Description', v.description], ['Added', formatDate(v.createdAt)]],
  defaults: (v) => ({ name: v?.name ?? '', location: v?.location ?? '', capacity: v?.capacity ?? '', description: v?.description ?? '' }),
  toBody: (v) => ({ ...v, capacity: Number(v.capacity) }),
  fields: (f) => (
    <>
      <FormField {...f} label="Venue name" name="name" rules={required('Name', 150)} />
      <FormField {...f} label="Location" name="location" rules={required('Location', 200)} />
      <FormField {...f} label="Capacity" name="capacity" type="number" min={1} rules={positiveInt('Capacity')} />
      <FormField {...f} label="Description" name="description" type="textarea" col="col-12"
        rules={{ maxLength: { value: 1000, message: 'At most 1000 characters' } }} />
    </>
  ),
};

export default function Venues() {
  return <ResourcePage key="Venues" config={config} />;
}
