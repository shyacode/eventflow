import { Link } from 'react-router-dom';

export default function StatCard({ label, value, icon, to }) {
  return (
    <Link to={to} className="card h-100 text-decoration-none">
      <div className="card-body d-flex justify-content-between align-items-center">
        <div>
          <div className="text-muted">{label}</div>
          <div className="stat-value">{value}</div>
        </div>
        <span className="stat-icon"><i className={`bi ${icon}`} /></span>
      </div>
    </Link>
  );
}
