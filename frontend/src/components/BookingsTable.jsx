import { useState } from 'react';
import { Button, Form } from 'react-bootstrap';
import { bookingApi } from '../api/bookingApi';
import { driverApi } from '../api/driverApi';
import { errMsg } from '../api/client';
import useFetch from '../hooks/useFetch';
import DataTable from './Table';
import FormModal from './FormModal';
import { Async, PageHeader, StatusBadge } from './Ui';
import { useToast } from './Toast';
import { dt, money } from '../utils/format';

/** All bookings with status filter. canManage = staff/admin: assign drivers and cancel. */
export default function BookingsTable({ canManage }) {
  const [status, setStatus] = useState('');
  const state = useFetch(() => bookingApi.all(status), [status]);
  const toast = useToast();
  const [assign, setAssign] = useState(null);
  const drivers = useFetch(() => (assign ? driverApi.available({ startDate: assign.startDate, endDate: assign.endDate }) : Promise.resolve([])), [assign]);

  const doAssign = async (v) => { await driverApi.assign(assign.id, Number(v.driverId)); toast('Driver assigned'); setAssign(null); state.reload(); };
  const cancel = async (b) => { if (!window.confirm(`Cancel booking #${b.id}?`)) return; try { await bookingApi.cancel(b.id); toast('Cancelled'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };

  return (
    <>
      <PageHeader title="Bookings">
        <Form.Select value={status} onChange={(e) => setStatus(e.target.value)} style={{ width: 170 }}>
          <option value="">All statuses</option>{['CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED'].map((s) => <option key={s}>{s}</option>)}
        </Form.Select>
      </PageHeader>
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} columns={[
          { header: '#', render: (b) => b.id }, { header: 'Customer', render: (b) => b.customerName },
          { header: 'Vehicle', render: (b) => <>{b.vehicleLabel}<div className="small text-muted">{b.plateNumber}</div></> },
          { header: 'Period', render: (b) => <span className="small">{dt(b.startDate)}<br />→ {dt(b.endDate)}</span> },
          { header: 'Branch', render: (b) => <span className="small">{b.pickupBranchName}{b.returnBranchId !== b.pickupBranchId && <> → {b.returnBranchName}</>}</span> },
          { header: 'Driver', render: (b) => b.withDriver ? (b.driverName || <span className="text-danger">Unassigned</span>) : 'Self-drive' },
          { header: 'Rent / Billed', render: (b) => <>{money(b.rentAmount)}<div className="small text-muted">{b.totalBilled != null && `billed ${money(b.totalBilled)}`}</div></> },
          { header: 'Status', render: (b) => <><StatusBadge value={b.status} />{b.late && <span className="badge bg-danger ms-1">LATE</span>}</> },
          ...(canManage ? [{ header: 'Actions', render: (b) => (
            <div className="d-flex gap-1">
              {b.withDriver && b.status === 'CONFIRMED' && <Button size="sm" onClick={() => setAssign(b)}>{b.driverName ? 'Reassign' : 'Assign driver'}</Button>}
              {b.status === 'CONFIRMED' && <Button size="sm" variant="outline-danger" onClick={() => cancel(b)}>Cancel</Button>}
            </div>) }] : []),
        ]} />
      )}</Async>
      <FormModal show={!!assign} title={`Assign driver - booking #${assign?.id}`} onClose={() => setAssign(null)} onSubmit={doAssign} submitLabel="Assign"
        fields={[{ name: 'driverId', label: 'Available drivers for this period', type: 'select', required: true, options: (drivers.data || []).map((d) => ({ value: d.id, label: d.fullName })),
          help: (drivers.data || []).length === 0 ? 'No drivers are free for this period.' : undefined }]} />
    </>
  );
}
