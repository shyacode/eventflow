import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import PageHeader from '../components/common/PageHeader';
import SearchBar from '../components/common/SearchBar';
import Pagination from '../components/common/Pagination';
import ErrorMessage from '../components/common/ErrorMessage';
import ConfirmDialog from '../components/common/ConfirmDialog';
import StatusBadge from '../components/common/StatusBadge';
import DataTable from '../components/tables/DataTable';
import RowActions from '../components/tables/RowActions';
import EventForm from '../components/forms/EventForm';
import { useFetch } from '../hooks/useFetch';
import { useDebounce } from '../hooks/useDebounce';
import { useToast } from '../context/ToastContext';
import { eventService } from '../services/eventService';
import { EVENT_STATUSES, formatDateTime, titleCase } from '../utils';

export default function Events() {
  const toast = useToast();
  const navigate = useNavigate();
  const [params, setParams] = useSearchParams();
  const urlKeyword = params.get('keyword') || '';
  const [keyword, setKeyword] = useState(urlKeyword);
  const search = useDebounce(keyword);
  const [status, setStatus] = useState('');
  const [category, setCategory] = useState('');
  const [sort, setSort] = useState({ sortBy: 'eventDate', sortDirection: 'asc' });
  const [page, setPage] = useState(0);
  const [dialog, setDialog] = useState(null);

  const { data, error, loading, reload } = useFetch(
    () => eventService.getPage({ page, size: 8, keyword: search, status, category, ...sort }),
    [page, search, status, category, sort]);
  const categories = useFetch(() => eventService.getCategories());

  useEffect(() => { setKeyword(urlKeyword); setPage(0); }, [urlKeyword]);
  useEffect(() => { if (data && page > 0 && !data.content.length) setPage(page - 1); }, [data, page]);
  useEffect(() => {
    if (params.get('new')) { setDialog({ type: 'form' }); setParams({}, { replace: true }); }
  }, [params, setParams]);

  const close = () => setDialog(null);
  const filter = (setter) => (value) => { setter(value); setPage(0); };
  const onSort = (key) => {
    setPage(0);
    setSort((s) => ({ sortBy: key, sortDirection: s.sortBy === key && s.sortDirection === 'asc' ? 'desc' : 'asc' }));
  };
  const saved = () => {
    toast.success(dialog.item ? 'Event updated' : 'Event created');
    close();
    reload();
    categories.reload();
  };
  const remove = async (event) => {
    try {
      await eventService.remove(event.id);
      toast.success('Event deleted');
      reload();
      categories.reload();
    } catch (e) {
      toast.error(e.message);
    }
  };

  const columns = [
    { header: 'Title', sortKey: 'title', render: (e) => <Link to={`/events/${e.id}`} className="fw-semibold">{e.title}</Link> },
    { header: 'Date', sortKey: 'eventDate', render: (e) => formatDateTime(e.eventDate) },
    { header: 'Organizer', render: (e) => e.organizer.name },
    { header: 'Venue', render: (e) => e.venue.name },
    { header: 'Category', sortKey: 'category', render: (e) => e.category },
    { header: 'Status', sortKey: 'status', render: (e) => <StatusBadge status={e.status} /> },
    { header: 'Registered', render: (e) => `${e.registrationCount} / ${e.registrationLimit}${e.waitlistCount ? ` (+${e.waitlistCount} waiting)` : ''}` },
    { header: 'Actions', render: (e) => (
      <RowActions actions={[
        { label: `View ${e.title}`, icon: 'bi-eye', onClick: () => navigate(`/events/${e.id}`) },
        { label: `Edit ${e.title}`, icon: 'bi-pencil', onClick: () => setDialog({ type: 'form', item: e }) },
        { label: `Delete ${e.title}`, icon: 'bi-trash', onClick: () => setDialog({ type: 'delete', item: e }) },
      ]} />
    ) },
  ];

  return (
    <>
      <PageHeader title="Events">
        <button type="button" className="btn btn-primary" onClick={() => setDialog({ type: 'form' })}>
          <i className="bi bi-plus-lg me-1" />Create event
        </button>
      </PageHeader>
      <div className="card">
        <div className="p-3 d-flex flex-wrap gap-2">
          <SearchBar value={keyword} onChange={filter(setKeyword)} placeholder="Search events" />
          <select className="form-select w-auto" aria-label="Filter by status" value={status} onChange={(e) => filter(setStatus)(e.target.value)}>
            <option value="">All statuses</option>
            {EVENT_STATUSES.map((s) => <option key={s} value={s}>{titleCase(s)}</option>)}
          </select>
          <select className="form-select w-auto" aria-label="Filter by category" value={category} onChange={(e) => filter(setCategory)(e.target.value)}>
            <option value="">All categories</option>
            {categories.data?.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <ErrorMessage error={error} onRetry={reload} />
        {!error && <DataTable columns={columns} rows={data?.content} loading={loading} sort={sort} onSort={onSort} />}
        {data && <Pagination {...data} onChange={setPage} />}
      </div>
      {dialog?.type === 'form' && <EventForm event={dialog.item} onSaved={saved} onClose={close} />}
      {dialog?.type === 'delete' && (
        <ConfirmDialog title="Delete event" onClose={close} onConfirm={() => remove(dialog.item)}
          message={`Delete “${dialog.item.title}”? Events with active registrations cannot be deleted.`} />
      )}
    </>
  );
}
