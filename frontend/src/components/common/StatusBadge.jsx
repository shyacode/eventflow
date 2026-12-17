import { titleCase } from '../../utils';

export default function StatusBadge({ status }) {
  return <span className={`status-badge status-${status}`}>{titleCase(status)}</span>;
}
