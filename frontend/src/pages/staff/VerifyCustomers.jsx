import { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';
import { verifyApi } from '../../api/verifyApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import FormModal from '../../components/FormModal';
import { Async, PageHeader, StatusBadge, openSecure } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { d, dt } from '../../utils/format';

export default function VerifyCustomers() {
  const pending = useFetch(verifyApi.pending);
  const customers = useFetch(verifyApi.customers);
  const toast = useToast();
  const [review, setReview] = useState(null);   // { doc, approve }
  const [black, setBlack] = useState(null);

  const reload = () => { pending.reload(); customers.reload(); };
  const submitReview = async (v) => {
    await (review.approve ? verifyApi.approve(review.doc.id, v.note) : verifyApi.reject(review.doc.id, v.note));
    toast(review.approve ? 'Document approved' : 'Document rejected'); setReview(null); reload();
  };
  const submitBlack = async (v) => { await verifyApi.blacklist(black.id, !black.blacklisted, v.reason); toast(black.blacklisted ? 'Blacklist lifted' : 'Customer blacklisted'); setBlack(null); reload(); };
  const view = (doc) => openSecure(doc.fileUrl).catch((e) => toast(errMsg(e), 'danger'));

  return (
    <>
      <PageHeader title="Customer verification" />
      <h5>Pending documents</h5>
      <Async state={pending}>{(rows) => (
        <DataTable rows={rows} empty="No documents waiting for review." columns={[
          { header: 'Customer', render: (r) => r.customerName }, { header: 'Type', render: (r) => r.type }, { header: 'Uploaded', render: (r) => dt(r.uploadedAt) },
          { header: 'File', render: (r) => r.fileUrl ? <Button size="sm" variant="link" onClick={() => view(r)}>View</Button> : <span className="text-muted small">(seed record)</span> },
          { header: '', render: (r) => <div className="d-flex gap-1"><Button size="sm" variant="success" onClick={() => setReview({ doc: r, approve: true })}>Approve</Button><Button size="sm" variant="outline-danger" onClick={() => setReview({ doc: r, approve: false })}>Reject</Button></div> },
        ]} />
      )}</Async>
      <h5 className="mt-4">Customers</h5>
      <Async state={customers}>{(rows) => (
        <DataTable rows={rows} columns={[
          { header: 'Customer', render: (c) => <>{c.fullName}<div className="small text-muted">{c.email}</div></> },
          { header: 'Age', render: (c) => <>{c.age}{c.age < 21 && <Badge bg="warning" text="dark" className="ms-1">under 21</Badge>}</> },
          { header: 'Licence', render: (c) => <>{c.licenseNumber || '—'}<div className="small">{d(c.licenseExpiry)} {c.licenseExpired && <Badge bg="danger">expired</Badge>}</div></> },
          { header: 'CNIC', render: (c) => <StatusBadge value={c.cnicStatus} /> }, { header: 'Licence doc', render: (c) => <StatusBadge value={c.licenseStatus} /> },
          { header: 'Verified', render: (c) => c.verified ? '✅' : '—' },
          { header: 'Blacklist', render: (c) => <Button size="sm" variant={c.blacklisted ? 'danger' : 'outline-secondary'} onClick={() => setBlack(c)}>{c.blacklisted ? 'Blacklisted - lift' : 'Blacklist'}</Button> },
        ]} />
      )}</Async>
      <FormModal show={!!review} title={`${review?.approve ? 'Approve' : 'Reject'} ${review?.doc.type} - ${review?.doc.customerName}`} onClose={() => setReview(null)} onSubmit={submitReview}
        submitLabel={review?.approve ? 'Approve' : 'Reject'} fields={[{ name: 'note', label: 'Note (shown to customer)', type: 'textarea', required: !review?.approve }]} />
      <FormModal show={!!black} title={black?.blacklisted ? `Lift blacklist - ${black?.fullName}` : `Blacklist ${black?.fullName}`} onClose={() => setBlack(null)} onSubmit={submitBlack}
        fields={black?.blacklisted ? [] : [{ name: 'reason', label: 'Reason', required: true }]} submitLabel="Confirm" />
    </>
  );
}
