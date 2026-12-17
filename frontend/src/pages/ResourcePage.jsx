import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import PageHeader from '../components/common/PageHeader';
import SearchBar from '../components/common/SearchBar';
import Pagination from '../components/common/Pagination';
import ErrorMessage from '../components/common/ErrorMessage';
import ModalForm from '../components/common/ModalForm';
import ConfirmDialog from '../components/common/ConfirmDialog';
import Modal from '../components/common/Modal';
import LoadingSpinner from '../components/common/LoadingSpinner';
import StatusBadge from '../components/common/StatusBadge';
import DataTable from '../components/tables/DataTable';
import RowActions from '../components/tables/RowActions';
import { useFetch } from '../hooks/useFetch';
import { useDebounce } from '../hooks/useDebounce';
import { useToast } from '../context/ToastContext';
import { formatDate } from '../utils';

function Details({ item, config, onClose }) {
  const { data, error, loading } = useFetch(() => config.service.getEvents(item.id), [item.id]);
  return (
    <Modal title={item.name} onClose={onClose} size="modal-lg">
      <dl className="row">
        {config.details(item).map(([label, value]) => (
          <div className="col-sm-6" key={label}><dt className="text-muted fw-normal">{label}</dt><dd>{value || '—'}</dd></div>
        ))}
      </dl>
      <h3 className="section-title">{config.eventsTitle}</h3>
      {loading && <LoadingSpinner />}
      <ErrorMessage error={error} />
      {data?.length === 0 && <p className="text-muted">No events.</p>}
      <ul className="list-group">
        {data?.map((e) => (
          <li key={e.id} className="list-group-item bg-transparent d-flex justify-content-between gap-2">
            <Link to={`/events/${e.id}`}>{e.title}</Link>
            <span className="text-nowrap">{formatDate(e.eventDate)} <StatusBadge status={e.status} /></span>
          </li>
        ))}
      </ul>
    </Modal>
  );
}

/** Shared list page for organizers, venues and attendees: search, sort, paginate, create, view, edit, delete. */
export default function ResourcePage({ config }) {
  const { service, singular, plural } = config;
  const toast = useToast();
  const [params, setParams] = useSearchParams();
  const [keyword, setKeyword] = useState('');
  const search = useDebounce(keyword);
  const [sort, setSort] = useState({ sortBy: 'name', sortDirection: 'asc' });
  const [page, setPage] = useState(0);
  const [dialog, setDialog] = useState(null);
  const { data, error, loading, reload } = useFetch(
    () => service.getPage({ page, size: 8, keyword: search, ...sort }), [service, page, search, sort]);

  useEffect(() => { if (data && page > 0 && !data.content.length) setPage(page - 1); }, [data, page]);
  useEffect(() => {
    if (params.get('new')) { setDialog({ type: 'form' }); setParams({}, { replace: true }); }
  }, [params, setParams]);

  const close = () => setDialog(null);
  const onSort = (key) => {
    setPage(0);
    setSort((s) => ({ sortBy: key, sortDirection: s.sortBy === key && s.sortDirection === 'asc' ? 'desc' : 'asc' }));
  };

  const save = async (values) => {
    const body = config.toBody(values);
    if (dialog.item) await service.update(dialog.item.id, body);
    else await service.create(body);
    toast.success(`${singular} ${dialog.item ? 'updated' : 'created'}`);
    close();
    reload();
  };

  const remove = async (item) => {
    try {
      await service.remove(item.id);
      toast.success(`${singular} deleted`);
      reload();
    } catch (e) {
      toast.error(e.message);
    }
  };

  const columns = [
    ...config.columns,
    { header: 'Actions', render: (row) => (
      <RowActions actions={[
        { label: `View ${row.name}`, icon: 'bi-eye', onClick: () => setDialog({ type: 'view', item: row }) },
        { label: `Edit ${row.name}`, icon: 'bi-pencil', onClick: () => setDialog({ type: 'form', item: row }) },
        { label: `Delete ${row.name}`, icon: 'bi-trash', onClick: () => setDialog({ type: 'delete', item: row }) },
      ]} />
    ) },
  ];

  return (
    <>
      <PageHeader title={plural}>
        <button type="button" className="btn btn-primary" onClick={() => setDialog({ type: 'form' })}>
          <i className="bi bi-plus-lg me-1" />Add {singular.toLowerCase()}
        </button>
      </PageHeader>
      <div className="card">
        <div className="p-3">
          <SearchBar value={keyword} placeholder={`Search ${plural.toLowerCase()}`}
            onChange={(v) => { setKeyword(v); setPage(0); }} />
        </div>
        <ErrorMessage error={error} onRetry={reload} />
        {!error && <DataTable columns={columns} rows={data?.content} loading={loading} sort={sort} onSort={onSort} />}
        {data && <Pagination {...data} onChange={setPage} />}
      </div>

      {dialog?.type === 'form' && (
        <ModalForm title={`${dialog.item ? 'Edit' : 'Add'} ${singular.toLowerCase()}`} onClose={close} onSubmit={save}
          defaultValues={config.defaults(dialog.item)}>
          {config.fields}
        </ModalForm>
      )}
      {dialog?.type === 'view' && <Details item={dialog.item} config={config} onClose={close} />}
      {dialog?.type === 'delete' && (
        <ConfirmDialog title={`Delete ${singular.toLowerCase()}`} onClose={close} onConfirm={() => remove(dialog.item)}
          message={`Delete “${dialog.item.name}”? This cannot be undone.`} />
      )}
    </>
  );
}
