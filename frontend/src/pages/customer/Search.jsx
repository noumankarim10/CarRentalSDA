import { useEffect, useMemo, useState } from 'react';
import { Alert, Badge, Button, Card, Col, Form, Row } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { fleetApi } from '../../api/fleetApi';
import { bookingApi } from '../../api/bookingApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import AppModal from '../../components/Modal';
import Stepper from '../../components/Stepper';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { days, money, toLocalInput } from '../../utils/format';

const tomorrow = (h, plus = 0) => { const x = new Date(); x.setDate(x.getDate() + 1 + plus); x.setHours(h, 0, 0, 0); return toLocalInput(x); };

export default function Search() {
  const branches = useFetch(fleetApi.branches);
  const categories = useFetch(fleetApi.categories);
  const rates = useFetch(fleetApi.rates);
  const [q, setQ] = useState({ city: '', branchId: '', category: '', maxPrice: '', transmission: '', startDate: tomorrow(10), endDate: tomorrow(10, 2) });
  const [results, setResults] = useState(null);
  const [err, setErr] = useState('');
  const [sel, setSel] = useState(null);
  const set = (k) => (e) => setQ({ ...q, [k]: e.target.value });

  const cities = useMemo(() => [...new Set((branches.data || []).map((b) => b.city))], [branches.data]);
  const search = async (e) => {
    e?.preventDefault(); setErr('');
    const params = Object.fromEntries(Object.entries(q).filter(([, v]) => v !== ''));
    try { setResults(await fleetApi.search(params)); } catch (ex) { setErr(errMsg(ex)); }
  };
  useEffect(() => { search(); /* eslint-disable-next-line */ }, []);

  return (
    <>
      <PageHeader title="Search & Book" />
      <Stepper steps={['Enter Ride Details', 'Choose a Vehicle', 'Payment & Deposit', 'Booking Summary']} active={sel ? 3 : results && results.length ? 2 : 1} />
      <Card className="panel mb-3"><div className="panel-head">Ride details</div><Card.Body>
        <Form onSubmit={search}><Row className="g-2">
          <Col sm={6} md={3}><Form.Label>City</Form.Label><Form.Select value={q.city} onChange={set('city')}><option value="">Any</option>{cities.map((c) => <option key={c}>{c}</option>)}</Form.Select></Col>
          <Col sm={6} md={3}><Form.Label>Branch</Form.Label><Form.Select value={q.branchId} onChange={set('branchId')}><option value="">Any</option>{(branches.data || []).filter((b) => !q.city || b.city === q.city).map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}</Form.Select></Col>
          <Col sm={6} md={2}><Form.Label>Category</Form.Label><Form.Select value={q.category} onChange={set('category')}><option value="">Any</option>{(categories.data || []).map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}</Form.Select></Col>
          <Col sm={6} md={2}><Form.Label>Max price/day</Form.Label><Form.Control type="number" min="0" value={q.maxPrice} onChange={set('maxPrice')} /></Col>
          <Col sm={6} md={2}><Form.Label>Transmission</Form.Label><Form.Select value={q.transmission} onChange={set('transmission')}><option value="">Any</option><option value="AUTOMATIC">Automatic</option><option value="MANUAL">Manual</option></Form.Select></Col>
          <Col sm={6} md={4}><Form.Label>Pickup</Form.Label><Form.Control type="datetime-local" required value={q.startDate} onChange={set('startDate')} /></Col>
          <Col sm={6} md={4}><Form.Label>Return</Form.Label><Form.Control type="datetime-local" required value={q.endDate} onChange={set('endDate')} /></Col>
          <Col md={4} className="d-flex align-items-end"><Button type="submit" className="w-100">Search live availability</Button></Col>
        </Row></Form>
      </Card.Body></Card>
      {err && <Alert variant="danger">{err}</Alert>}
      {results && results.length === 0 && <Alert variant="info">No vehicles are available for these filters and dates.</Alert>}
      <Row className="g-3">
        {(results || []).map((v) => (
          <Col key={v.id} sm={6} lg={4}><Card className="h-100 shadow-sm">
            {v.photoUrl ? <Card.Img variant="top" src={v.photoUrl} className="vehicle-img" /> : <div className="vehicle-img">🚗</div>}
            <Card.Body>
              <Card.Title className="d-flex justify-content-between">{v.make} {v.model}<Badge bg="success">{money(v.dailyRate)}/day</Badge></Card.Title>
              <div className="small text-muted mb-2">{v.categoryName} · {v.transmission} · {v.modelYear} · {v.color}<br />{v.branchName}, {v.city} · <StatusBadge value={v.status} /></div>
              <Button onClick={() => setSel(v)} className="w-100">Book this car</Button>
            </Card.Body>
          </Card></Col>
        ))}
      </Row>
      {sel && <BookModal vehicle={sel} q={q} branches={branches.data || []} rates={rates.data} onClose={() => setSel(null)} />}
    </>
  );
}

function BookModal({ vehicle, q, branches, rates, onClose }) {
  const nav = useNavigate();
  const toast = useToast();
  const [withDriver, setWithDriver] = useState(false);
  const [returnBranchId, setReturnBranchId] = useState(vehicle.branchId);
  const [card, setCard] = useState({ number: '4242 4242 4242 4242', expiry: '12/30', cvv: '123' });
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);

  const n = days(q.startDate, q.endDate);
  const rent = Number(vehicle.dailyRate) * n;
  const driver = withDriver && rates ? Number(rates.driverPerDay) * n : 0;
  const branchFee = rates && Number(returnBranchId) !== vehicle.branchId ? Number(rates.differentBranchFee) : 0;
  const deposit = rates ? rent * Number(rates.depositRate) : 0;

  const pay = async () => {
    setBusy(true); setErr('');
    try {
      await bookingApi.create({ vehicleId: vehicle.id, startDate: q.startDate, endDate: q.endDate, withDriver, returnBranchId: Number(returnBranchId), paymentMethod: 'CARD (simulated)' });
      toast('Booking confirmed - deposit paid'); nav('/customer/bookings');
    } catch (ex) { setErr(errMsg(ex)); } finally { setBusy(false); }
  };
  return (
    <AppModal show onClose={onClose} title={`Book ${vehicle.make} ${vehicle.model}`}
      footer={<><Button variant="secondary" onClick={onClose}>Cancel</Button><Button disabled={busy} onClick={pay}>{busy ? 'Processing…' : `Pay deposit ${money(deposit)}`}</Button></>}>
      {err && <Alert variant="danger">{err}</Alert>}
      <p className="small text-muted">{q.startDate.replace('T', ' ')} → {q.endDate.replace('T', ' ')} ({n} day{n > 1 ? 's' : ''})</p>
      <Form.Check className="mb-2" type="switch" label="Add a driver (Rs/day extra)" checked={withDriver} onChange={(e) => setWithDriver(e.target.checked)} />
      <Form.Group className="mb-3"><Form.Label>Return branch (different branch adds a fee)</Form.Label>
        <Form.Select value={returnBranchId} onChange={(e) => setReturnBranchId(e.target.value)}>{branches.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}</Form.Select></Form.Group>
      <div className="border rounded p-2 mb-3 small">
        <div className="d-flex justify-content-between"><span>Rent ({n} × {money(vehicle.dailyRate)})</span><span>{money(rent)}</span></div>
        {withDriver && <div className="d-flex justify-content-between"><span>Driver (billed at return)</span><span>{money(driver)}</span></div>}
        {branchFee > 0 && <div className="d-flex justify-content-between"><span>Different-branch fee (billed at return)</span><span>{money(branchFee)}</span></div>}
        <hr className="my-1" /><div className="d-flex justify-content-between fw-bold"><span>Security deposit now ({rates ? Number(rates.depositRate) * 100 : 50}% of rent)</span><span>{money(deposit)}</span></div>
      </div>
      <Alert variant="secondary" className="py-2 small">Simulated payment - no real card is charged.</Alert>
      <Row className="g-2">
        <Col xs={12}><Form.Control value={card.number} onChange={(e) => setCard({ ...card, number: e.target.value })} aria-label="Card number" /></Col>
        <Col xs={6}><Form.Control value={card.expiry} onChange={(e) => setCard({ ...card, expiry: e.target.value })} aria-label="Expiry" /></Col>
        <Col xs={6}><Form.Control value={card.cvv} onChange={(e) => setCard({ ...card, cvv: e.target.value })} aria-label="CVV" /></Col>
      </Row>
    </AppModal>
  );
}
