import LoadingSpinner from '../common/LoadingSpinner';
import EmptyState from '../common/EmptyState';

export default function DataTable({ columns, rows, loading, sort, onSort, emptyTitle }) {
  if (loading && !rows?.length) return <LoadingSpinner />;
  if (!rows?.length) return <EmptyState title={emptyTitle || 'No records found'} />;
  return (
    <div className="table-responsive" aria-busy={loading}>
      <table className="table table-hover">
        <thead>
          <tr>
            {columns.map((c) => {
              const active = sort?.sortBy === c.sortKey;
              return (
                <th key={c.header} scope="col"
                  aria-sort={c.sortKey && active ? (sort.sortDirection === 'asc' ? 'ascending' : 'descending') : undefined}>
                  {c.sortKey && onSort ? (
                    <button type="button" className="th-sort" onClick={() => onSort(c.sortKey)}>
                      {c.header}{' '}
                      <i className={`bi ${active ? (sort.sortDirection === 'asc' ? 'bi-arrow-up' : 'bi-arrow-down') : 'bi-arrow-down-up'}`} />
                    </button>
                  ) : c.header}
                </th>
              );
            })}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>{columns.map((c) => <td key={c.header}>{c.render(row)}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
