import PageHeader from '../components/common/PageHeader';
import LoadingSpinner from '../components/common/LoadingSpinner';
import ErrorMessage from '../components/common/ErrorMessage';
import { ChartCard, RankChart, StatusDonut, TrendChart } from '../components/common/Charts';
import { useFetch } from '../hooks/useFetch';
import { analyticsService } from '../services/eventService';

export default function Reports() {
  const { data: d, error, loading, reload } = useFetch(() => analyticsService.getDashboard());
  if (error) return <><PageHeader title="Reports" /><ErrorMessage error={error} onRetry={reload} /></>;
  if (loading || !d) return <LoadingSpinner label="Loading reports" />;
  return (
    <>
      <PageHeader title="Reports" subtitle="Rankings count confirmed registrations">
        <button type="button" className="btn btn-outline-primary" onClick={reload}><i className="bi bi-arrow-clockwise me-1" />Refresh</button>
      </PageHeader>
      <div className="card tinted mb-3"><div className="card-body">
        <div className="text-muted">Total events</div><div className="stat-value">{d.totalEvents}</div>
      </div></div>
      <div className="row g-3">
        <div className="col-lg-6"><ChartCard title="Events by status" data={d.eventsByStatus} labelHeader="Status"><StatusDonut data={d.eventsByStatus} /></ChartCard></div>
        <div className="col-lg-6"><ChartCard title="Registrations by event (top 8)" data={d.registrationsByEvent} labelHeader="Event"><RankChart data={d.registrationsByEvent} /></ChartCard></div>
        <div className="col-lg-6"><ChartCard title="Popular venues" data={d.popularVenues} labelHeader="Venue"><RankChart data={d.popularVenues} /></ChartCard></div>
        <div className="col-lg-6"><ChartCard title="Monthly registration trends" data={d.registrationsByMonth} labelHeader="Month"><TrendChart data={d.registrationsByMonth} /></ChartCard></div>
      </div>
    </>
  );
}
