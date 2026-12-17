import { Link } from 'react-router-dom';
import PageHeader from '../components/common/PageHeader';
import StatCard from '../components/common/StatCard';
import LoadingSpinner from '../components/common/LoadingSpinner';
import ErrorMessage from '../components/common/ErrorMessage';
import EmptyState from '../components/common/EmptyState';
import StatusBadge from '../components/common/StatusBadge';
import { ChartCard, StatusDonut, TrendChart } from '../components/common/Charts';
import { useFetch } from '../hooks/useFetch';
import { analyticsService } from '../services/eventService';
import { formatDate, titleCase } from '../utils';

function ListCard({ title, items, render }) {
  return (
    <section className="card h-100"><div className="card-body">
      <h2 className="section-title">{title}</h2>
      {!items.length && <EmptyState title="Nothing to show" />}
      <ul className="list-unstyled m-0">{items.map((i) => <li key={i.id} className="py-2 border-bottom">{render(i)}</li>)}</ul>
    </div></section>
  );
}

const eventRow = (e) => (
  <div className="d-flex justify-content-between gap-2">
    <div><Link to={`/events/${e.id}`} className="fw-semibold">{e.title}</Link><div className="text-muted">{formatDate(e.eventDate)} · {e.venue.name}</div></div>
    <div><StatusBadge status={e.status} /></div>
  </div>
);

export default function Dashboard() {
  const { data: d, error, loading, reload } = useFetch(() => analyticsService.getDashboard());
  if (error) return <><PageHeader title="Dashboard" /><ErrorMessage error={error} onRetry={reload} /></>;
  if (loading || !d) return <LoadingSpinner label="Loading dashboard" />;

  const actions = [
    ['/events?new=1', 'bi-calendar-plus', 'Create event'],
    ['/registrations?new=1', 'bi-ticket-perforated', 'New registration'],
    ['/attendees?new=1', 'bi-person-plus', 'Add attendee'],
    ['/organizers?new=1', 'bi-person-badge', 'Add organizer'],
    ['/venues?new=1', 'bi-geo-alt', 'Add venue'],
  ];

  return (
    <>
      <PageHeader title="Dashboard" subtitle="Your events at a glance" />
      <div className="row g-3 mb-3">
        <div className="col-sm-6 col-xl-3"><StatCard label="Total Events" value={d.totalEvents} icon="bi-calendar-event" to="/events" /></div>
        <div className="col-sm-6 col-xl-3"><StatCard label="Total Organizers" value={d.totalOrganizers} icon="bi-person-badge" to="/organizers" /></div>
        <div className="col-sm-6 col-xl-3"><StatCard label="Total Venues" value={d.totalVenues} icon="bi-geo-alt" to="/venues" /></div>
        <div className="col-sm-6 col-xl-3"><StatCard label="Total Attendees" value={d.totalAttendees} icon="bi-people" to="/attendees" /></div>
      </div>
      <div className="card tinted mb-3"><div className="card-body d-flex flex-wrap gap-2 align-items-center">
        <h2 className="section-title m-0 me-2">Quick actions</h2>
        {actions.map(([to, icon, label]) => <Link key={to} to={to} className="btn btn-outline-primary"><i className={`bi ${icon} me-1`} />{label}</Link>)}
      </div></div>
      <div className="row g-3 mb-3">
        <div className="col-xl-8"><ChartCard title="Events over time" data={d.eventsByMonth} labelHeader="Month"><TrendChart data={d.eventsByMonth} area /></ChartCard></div>
        <div className="col-xl-4"><ChartCard title="Event status" data={d.eventsByStatus} labelHeader="Status"><StatusDonut data={d.eventsByStatus} /></ChartCard></div>
        <div className="col-12">
          <ChartCard title="Registration statistics (last 12 months)" data={d.registrationsByMonth} labelHeader="Month">
            <div className="d-flex flex-wrap gap-4 mb-2">
              {d.registrationsByStatus.map((s) => <div key={s.name}><div className="text-muted">{titleCase(s.name)}</div><div className="stat-value">{s.value}</div></div>)}
            </div>
            <TrendChart data={d.registrationsByMonth} />
          </ChartCard>
        </div>
      </div>
      <div className="row g-3">
        <div className="col-xl-4"><ListCard title="Upcoming events" items={d.upcomingEvents} render={eventRow} /></div>
        <div className="col-xl-4"><ListCard title="Recent events" items={d.recentEvents} render={eventRow} /></div>
        <div className="col-xl-4">
          <ListCard title="Recent registrations" items={d.recentRegistrations} render={(r) => (
            <div className="d-flex justify-content-between gap-2">
              <div><div className="fw-semibold">{r.attendeeName}</div><Link to={`/events/${r.eventId}`}>{r.eventTitle}</Link></div>
              <div><StatusBadge status={r.status} /></div>
            </div>
          )} />
        </div>
      </div>
    </>
  );
}
