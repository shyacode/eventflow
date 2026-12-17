import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import PageHeader from '../components/common/PageHeader';
import SearchBar from '../components/common/SearchBar';
import Pagination from '../components/common/Pagination';
import ErrorMessage from '../components/common/ErrorMessage';
import RegistrationTable from '../components/tables/RegistrationTable';
import RegistrationForm from '../components/forms/RegistrationForm';
import { useFetch } from '../hooks/useFetch';
import { useDebounce } from '../hooks/useDebounce';
import { useToast } from '../context/ToastContext';
import { registrationService } from '../services/registrationService';
import { REGISTRATION_STATUSES, titleCase } from '../utils';

export default function Registrations() {
  const toast = useToast();
  const [params, setParams] = useSearchParams();
  const [keyword, setKeyword] = useState('');
  const search = useDebounce(keyword);
  const [status, setStatus] = useState('');
  const [sort, setSort] = useState({ sortBy: 'registeredAt', sortDirection: 'desc' });
  const [page, setPage] = useState(0);
  const [adding, setAdding] = useState(false);
  const { data, error, loading, reload } = useFetch(
    () => registrationService.getPage({ page, size: 10, keyword: search, status, ...sort }), [page, search, status, sort]);

  useEffect(() => { if (data && page > 0 && !data.content.length) setPage(page - 1); }, [data, page]);
  useEffect(() => {
    if (params.get('new')) { setAdding(true); setParams({}, { replace: true }); }
  }, [params, setParams]);

  const onSort = (key) => {
    setPage(0);
    setSort((s) => ({ sortBy: key, sortDirection: s.sortBy === key && s.sortDirection === 'asc' ? 'desc' : 'asc' }));
  };

  return (
    <>
      <PageHeader title="Registrations">
        <button type="button" className="btn btn-primary" onClick={() => setAdding(true)}>
          <i className="bi bi-plus-lg me-1" />New registration
        </button>
      </PageHeader>
      <div className="card">
        <div className="p-3 d-flex flex-wrap gap-2">
          <SearchBar value={keyword} placeholder="Search event, name or email" onChange={(v) => { setKeyword(v); setPage(0); }} />
          <select className="form-select w-auto" aria-label="Filter by status" value={status}
            onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
            <option value="">All statuses</option>
            {REGISTRATION_STATUSES.map((s) => <option key={s} value={s}>{titleCase(s)}</option>)}
          </select>
        </div>
        <ErrorMessage error={error} onRetry={reload} />
        {!error && <RegistrationTable rows={data?.content} loading={loading} sort={sort} onSort={onSort} onChanged={reload} />}
        {data && <Pagination {...data} onChange={setPage} />}
      </div>
      {adding && (
        <RegistrationForm onClose={() => setAdding(false)} onSaved={(r) => {
          toast.success(r.status === 'WAITLISTED' ? 'Event is full: added to the waitlist' : 'Registration confirmed');
          setAdding(false);
          reload();
        }} />
      )}
    </>
  );
}
