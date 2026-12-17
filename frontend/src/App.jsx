import { Link, Route, Routes } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import EmptyState from './components/common/EmptyState';
import Dashboard from './pages/Dashboard';
import Events from './pages/Events';
import EventDetails from './pages/EventDetails';
import Organizers from './pages/Organizers';
import Venues from './pages/Venues';
import Attendees from './pages/Attendees';
import Registrations from './pages/Registrations';
import Reports from './pages/Reports';
import Settings from './pages/Settings';

export default function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<Dashboard />} />
        <Route path="events" element={<Events />} />
        <Route path="events/:id" element={<EventDetails />} />
        <Route path="organizers" element={<Organizers key="organizers" />} />
        <Route path="venues" element={<Venues key="venues" />} />
        <Route path="attendees" element={<Attendees key="attendees" />} />
        <Route path="registrations" element={<Registrations />} />
        <Route path="reports" element={<Reports />} />
        <Route path="settings" element={<Settings />} />
        <Route path="*" element={<EmptyState title="Page not found"><Link to="/">Go to the dashboard</Link></EmptyState>} />
      </Route>
    </Routes>
  );
}
