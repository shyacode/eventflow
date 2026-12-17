import PageHeader from '../components/common/PageHeader';
import { useTheme } from '../context/ThemeContext';
import { useFetch } from '../hooks/useFetch';
import { analyticsService } from '../services/eventService';
import { API_BASE_URL } from '../services/api';

export default function Settings() {
  const { theme, setTheme } = useTheme();
  const health = useFetch(() => analyticsService.getHealth());
  const connected = !health.error && health.data?.database === 'UP';
  const status = health.loading ? 'Checking…'
    : health.error ? 'API unreachable' : connected ? 'Connected (API and database up)' : 'API up, database down';
  return (
    <>
      <PageHeader title="Settings" />
      <div className="row g-3">
        <div className="col-lg-4"><section className="card h-100"><div className="card-body">
          <h2 className="section-title">Theme preferences</h2>
          {[['light', 'Light (burgundy sidebar, ivory content)'], ['dark', 'Dark']].map(([value, label]) => (
            <div className="form-check mb-2" key={value}>
              <input className="form-check-input" type="radio" name="theme" id={`theme-${value}`} checked={theme === value} onChange={() => setTheme(value)} />
              <label className="form-check-label" htmlFor={`theme-${value}`}>{label}</label>
            </div>
          ))}
          <div className="text-muted">Saved in this browser.</div>
        </div></section></div>
        <div className="col-lg-4"><section className="card h-100"><div className="card-body">
          <h2 className="section-title">Application</h2>
          <div>EventFlow 1.0.0</div>
          <div className="text-muted">React frontend with a Spring Boot and PostgreSQL backend.</div>
          <a href={API_BASE_URL.replace(/\/api\/?$/, '/swagger-ui.html')} target="_blank" rel="noreferrer">Open Swagger UI</a>
        </div></section></div>
        <div className="col-lg-4"><section className="card h-100"><div className="card-body">
          <h2 className="section-title">Backend connection</h2>
          <div role="status"><i className={`bi ${connected ? 'bi-check-circle' : 'bi-exclamation-circle'} me-2`} />{status}</div>
          <div className="text-muted text-break my-2">{API_BASE_URL}</div>
          <button type="button" className="btn btn-outline-primary" onClick={health.reload}>Check again</button>
        </div></section></div>
      </div>
    </>
  );
}
