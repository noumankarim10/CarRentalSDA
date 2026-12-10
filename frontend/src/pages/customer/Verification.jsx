import { useState } from 'react';
import { Alert, Button, Card, Col, Form, Row } from 'react-bootstrap';
import { verifyApi } from '../../api/verifyApi';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { useAuth } from '../../context/AuthContext';
import { errMsg } from '../../api/client';
import { dt } from '../../utils/format';

export default function Verification() {
  const state = useFetch(verifyApi.mine);
  const { user, refreshUser } = useAuth();
  const toast = useToast();
  const [type, setType] = useState('CNIC');
  const [file, setFile] = useState(null);
  const [lic, setLic] = useState({ licenseNumber: user.licenseNumber || '', licenseExpiry: user.licenseExpiry || '' });
  const [err, setErr] = useState('');

  const submit = async (e) => {
    e.preventDefault(); setErr('');
    const f = new FormData();
    f.append('type', type); f.append('file', file);
    if (type === 'LICENSE') { if (lic.licenseNumber) f.append('licenseNumber', lic.licenseNumber); if (lic.licenseExpiry) f.append('licenseExpiry', lic.licenseExpiry); }
    try { await verifyApi.upload(f); toast('Uploaded - waiting for staff approval'); e.target.reset(); setFile(null); state.reload(); refreshUser(); } catch (ex) { setErr(errMsg(ex)); }
  };
  return (
    <>
      <PageHeader title="Identity verification" />
      <Row className="g-3">
        <Col md={5}><Card className="shadow-sm"><Card.Body>
          <Card.Title>Upload a document</Card.Title>
          {err && <Alert variant="danger">{err}</Alert>}
          <Form onSubmit={submit}>
            <Form.Group className="mb-3"><Form.Label>Document</Form.Label>
              <Form.Select value={type} onChange={(e) => setType(e.target.value)}><option value="CNIC">CNIC</option><option value="LICENSE">Driving licence</option></Form.Select></Form.Group>
            {type === 'LICENSE' && (<>
              <Form.Group className="mb-3"><Form.Label>Licence number</Form.Label><Form.Control value={lic.licenseNumber} onChange={(e) => setLic({ ...lic, licenseNumber: e.target.value })} /></Form.Group>
              <Form.Group className="mb-3"><Form.Label>Licence expiry</Form.Label><Form.Control type="date" required value={lic.licenseExpiry} onChange={(e) => setLic({ ...lic, licenseExpiry: e.target.value })} /></Form.Group>
            </>)}
            <Form.Group className="mb-3"><Form.Label>File (JPG, PNG or PDF)</Form.Label><Form.Control type="file" required accept=".jpg,.jpeg,.png,.webp,.pdf" onChange={(e) => setFile(e.target.files[0])} /></Form.Group>
            <Button type="submit">Upload</Button>
          </Form>
        </Card.Body></Card></Col>
        <Col md={7}>
          <Async state={state}>{(rows) => (
            <DataTable rows={rows} empty="No documents uploaded yet." columns={[
              { header: 'Type', render: (r) => r.type }, { header: 'Uploaded', render: (r) => dt(r.uploadedAt) },
              { header: 'Status', render: (r) => <StatusBadge value={r.status} /> }, { header: 'Note', render: (r) => r.reviewNote || '—' },
            ]} />
          )}</Async>
        </Col>
      </Row>
    </>
  );
}
