import { useState } from 'react';
import { Button, Form } from 'react-bootstrap';
import { feedbackApi } from '../api/feedbackApi';
import useFetch from '../hooks/useFetch';
import DataTable from './Table';
import { Async, PageHeader, StatusBadge } from './Ui';
import FormModal from './FormModal';
import { useToast } from './Toast';
import { dt } from '../utils/format';

/** Staff/Admin complaint queue: OPEN -> RESOLVED. */
export default function ComplaintsPage() {
  const state = useFetch(feedbackApi.complaints);
  const ratings = useFetch(feedbackApi.all);
  const toast = useToast();
  const [target, setTarget] = useState(null);
  const [filter, setFilter] = useState('');

  const save = async (v) => { await feedbackApi.resolve(target.id, v.resolution); toast('Complaint resolved'); setTarget(null); state.reload(); };
  return (
    <>
      <PageHeader title="Complaints">
        <Form.Select value={filter} onChange={(e) => setFilter(e.target.value)} style={{ width: 160 }}>
          <option value="">All</option><option value="OPEN">Open</option><option value="RESOLVED">Resolved</option>
        </Form.Select>
      </PageHeader>
      <Async state={state}>
        {(rows) => (
          <DataTable rows={rows.filter((r) => !filter || r.status === filter)} columns={[
            { header: '#', render: (r) => r.id },
            { header: 'Customer', render: (r) => r.customerName },
            { header: 'Booking', render: (r) => r.bookingId ? `#${r.bookingId}` : '—' },
            { header: 'Subject', render: (r) => <><strong>{r.subject}</strong><div className="small text-muted">{r.description}</div></> },
            { header: 'Filed', render: (r) => dt(r.createdAt) },
            { header: 'Status', render: (r) => <StatusBadge value={r.status} /> },
            { header: 'Resolution', render: (r) => r.resolution ? <span className="small">{r.resolution}<br /><em>{r.resolvedBy}</em></span> : '—' },
            { header: '', render: (r) => r.status === 'OPEN' && <Button size="sm" onClick={() => setTarget(r)}>Resolve</Button> },
          ]} />
        )}
      </Async>
      <h5 className="mt-4">Customer ratings</h5>
      <Async state={ratings}>
        {(rows) => <DataTable rows={rows} columns={[
          { header: 'Booking', render: (r) => `#${r.bookingId}` }, { header: 'Customer', render: (r) => r.customerName },
          { header: 'Rating', render: (r) => '★'.repeat(r.rating) + '☆'.repeat(5 - r.rating) }, { header: 'Comment', render: (r) => r.comment },
        ]} />}
      </Async>
      <FormModal show={!!target} title={`Resolve complaint #${target?.id}`} onClose={() => setTarget(null)} onSubmit={save} submitLabel="Mark resolved"
        fields={[{ name: 'resolution', label: 'Resolution / action taken', type: 'textarea', required: true }]} />
    </>
  );
}
