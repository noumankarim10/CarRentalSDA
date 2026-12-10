import { useState } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { bookingApi } from '../../api/bookingApi';
import { feedbackApi } from '../../api/feedbackApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import FormModal from '../../components/FormModal';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { dt } from '../../utils/format';

export default function Feedback() {
  const bookings = useFetch(bookingApi.mine);
  const complaints = useFetch(feedbackApi.complaints);
  const toast = useToast();
  const [rate, setRate] = useState(null);
  const [complain, setComplain] = useState(false);

  const saveRating = async (v) => { await feedbackApi.rate({ bookingId: rate.id, rating: Number(v.rating), comment: v.comment }); toast('Thanks for your feedback!'); setRate(null); };
  const saveComplaint = async (v) => { await feedbackApi.fileComplaint({ bookingId: v.bookingId ? Number(v.bookingId) : null, subject: v.subject, description: v.description }); toast('Complaint filed'); setComplain(false); complaints.reload(); };

  return (
    <>
      <PageHeader title="Feedback & complaints"><Button variant="outline-danger" onClick={() => setComplain(true)}>File a complaint</Button></PageHeader>
      <Row className="g-4">
        <Col lg={6}>
          <h5>Rate a completed rental</h5>
          <Async state={bookings}>{(rows) => (
            <DataTable rows={rows.filter((b) => b.status === 'COMPLETED')} empty="No completed rentals to rate yet." columns={[
              { header: '#', render: (b) => b.id }, { header: 'Vehicle', render: (b) => b.vehicleLabel }, { header: 'Returned', render: (b) => dt(b.returnedAt) },
              { header: '', render: (b) => <Button size="sm" onClick={() => setRate(b)}>Rate</Button> },
            ]} />
          )}</Async>
        </Col>
        <Col lg={6}>
          <h5>My complaints</h5>
          <Async state={complaints}>{(rows) => (
            <DataTable rows={rows} empty="No complaints filed." columns={[
              { header: 'Subject', render: (c) => <>{c.subject}<div className="small text-muted">{dt(c.createdAt)}</div></> },
              { header: 'Status', render: (c) => <StatusBadge value={c.status} /> }, { header: 'Resolution', render: (c) => c.resolution || '—' },
            ]} />
          )}</Async>
        </Col>
      </Row>
      <FormModal show={!!rate} title={`Rate booking #${rate?.id}`} onClose={() => setRate(null)} onSubmit={saveRating} initial={{ rating: '5' }}
        fields={[{ name: 'rating', label: 'Rating (1-5)', type: 'select', required: true, options: [1, 2, 3, 4, 5].map((n) => ({ value: String(n), label: '★'.repeat(n) })) },
          { name: 'comment', label: 'Comment', type: 'textarea' }]} />
      <FormModal show={complain} title="File a complaint" onClose={() => setComplain(false)} onSubmit={saveComplaint}
        fields={[{ name: 'bookingId', label: 'Related booking (optional)', type: 'select', options: (bookings.data || []).map((b) => ({ value: b.id, label: `#${b.id} ${b.vehicleLabel}` })) },
          { name: 'subject', label: 'Subject', required: true }, { name: 'description', label: 'Describe the problem', type: 'textarea', required: true }]} />
    </>
  );
}
