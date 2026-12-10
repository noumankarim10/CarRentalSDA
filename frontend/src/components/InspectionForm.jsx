import { useState } from 'react';
import { Alert, Button, Col, Form, Row } from 'react-bootstrap';
import { inspectionApi } from '../api/inspectionApi';
import { errMsg } from '../api/client';
import { toLocalInput } from '../utils/format';

/** Pickup / return inspection: fuel %, odometer km, condition photos (+ return time, branch and damage on return). */
export default function InspectionForm({ booking, mode, branches = [], onDone }) {
  const isReturn = mode === 'return';
  const [f, setF] = useState({ fuelPercent: '', odometerKm: '', notes: '', newDamage: false, returnedAt: '', returnBranchId: booking.returnBranchId });
  const [files, setFiles] = useState([]);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value });

  const submit = async (e) => {
    e.preventDefault(); setErr(''); setBusy(true);
    const form = new FormData();
    form.append('bookingId', booking.id); form.append('fuelPercent', f.fuelPercent); form.append('odometerKm', f.odometerKm);
    form.append('newDamage', f.newDamage); if (f.notes) form.append('notes', f.notes);
    if (isReturn) { if (f.returnedAt) form.append('returnedAt', f.returnedAt); form.append('returnBranchId', f.returnBranchId); }
    files.forEach((x) => form.append('photos', x));
    try { onDone(await (isReturn ? inspectionApi.returnVehicle(form) : inspectionApi.pickup(form))); } catch (ex) { setErr(errMsg(ex)); } finally { setBusy(false); }
  };
  return (
    <Form onSubmit={submit}>
      {err && <Alert variant="danger">{err}</Alert>}
      <p className="small text-muted">Booking #{booking.id} · {booking.vehicleLabel} ({booking.plateNumber}) · {booking.customerName}</p>
      <Row className="g-3">
        <Col sm={6}><Form.Label>Fuel level (%) *</Form.Label><Form.Control type="number" min="0" max="100" required value={f.fuelPercent} onChange={set('fuelPercent')} /></Col>
        <Col sm={6}><Form.Label>Odometer (km) *</Form.Label><Form.Control type="number" min="0" required value={f.odometerKm} onChange={set('odometerKm')} /></Col>
        {isReturn && <>
          <Col sm={6}><Form.Label>Actual return time (blank = now)</Form.Label><Form.Control type="datetime-local" max={toLocalInput(new Date(Date.now() + 30 * 86400000))} value={f.returnedAt} onChange={set('returnedAt')} /></Col>
          <Col sm={6}><Form.Label>Returned at branch</Form.Label><Form.Select value={f.returnBranchId} onChange={set('returnBranchId')}>{branches.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}</Form.Select></Col>
          <Col xs={12}><Form.Check label="New damage found (Rs 5,000 flat charge)" checked={f.newDamage} onChange={set('newDamage')} /></Col>
        </>}
        <Col xs={12}><Form.Label>Condition notes</Form.Label><Form.Control as="textarea" rows={2} value={f.notes} onChange={set('notes')} /></Col>
        <Col xs={12}><Form.Label>Condition photos</Form.Label><Form.Control type="file" multiple accept="image/*" onChange={(e) => setFiles([...e.target.files])} /></Col>
        <Col xs={12}><Button type="submit" disabled={busy}>{busy ? 'Saving…' : isReturn ? 'Record return & generate bill' : 'Record pickup'}</Button></Col>
      </Row>
    </Form>
  );
}
