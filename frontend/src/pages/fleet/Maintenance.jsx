import { useState } from 'react';
import { Alert, Button, Form } from 'react-bootstrap';
import { adminApi } from '../../api/adminApi';
import { maintenanceApi } from '../../api/maintenanceApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import FormModal from '../../components/FormModal';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { d, dt, money } from '../../utils/format';

export default function Maintenance() {
  const [vehicleId, setVehicleId] = useState('');
  const state = useFetch(() => maintenanceApi.list(vehicleId ? { vehicleId } : {}), [vehicleId]);
  const vehicles = useFetch(adminApi.vehicles);
  const toast = useToast();
  const [sched, setSched] = useState(false);
  const [done, setDone] = useState(null);

  const act = async (fn, ok) => { try { await fn(); toast(ok); state.reload(); vehicles.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };
  const schedule = async (v) => {
    await maintenanceApi.schedule({ vehicleId: Number(v.vehicleId), description: v.description, dueDate: v.dueDate || null, dueKm: v.dueKm ? Number(v.dueKm) : null });
    toast('Service scheduled'); setSched(false); state.reload();
  };
  const complete = async (v) => { await maintenanceApi.complete(done.id, { cost: v.cost ? Number(v.cost) : null, notes: v.notes }); toast('Maintenance completed'); setDone(null); state.reload(); vehicles.reload(); };

  return (
    <>
      <PageHeader title="Maintenance">
        <Form.Select value={vehicleId} onChange={(e) => setVehicleId(e.target.value)} style={{ width: 220 }}>
          <option value="">All vehicles (history)</option>{(vehicles.data || []).map((v) => <option key={v.id} value={v.id}>{v.make} {v.model} - {v.plateNumber}</option>)}
        </Form.Select>
        <Button onClick={() => setSched(true)}>+ Schedule service</Button>
      </PageHeader>
      <Async state={state}>{(rows) => {
        const due = rows.filter((m) => m.due);
        return (
          <>
            {due.length > 0 && <Alert variant="warning"><strong>Service due ({due.length}):</strong> {due.map((m) => `${m.vehicleLabel} (${m.plateNumber})`).join(', ')}</Alert>}
            <DataTable rows={rows} columns={[
              { header: 'Vehicle', render: (m) => <>{m.vehicleLabel}<div className="small text-muted">{m.plateNumber} · {m.vehicleOdometerKm.toLocaleString()} km</div></> },
              { header: 'Service', render: (m) => m.description },
              { header: 'Due', render: (m) => <>{m.dueDate && d(m.dueDate)}{m.dueDate && m.dueKm && ' / '}{m.dueKm && `${m.dueKm.toLocaleString()} km`}{m.due && <span className="badge bg-danger ms-1">DUE</span>}</> },
              { header: 'Status', render: (m) => <StatusBadge value={m.status} /> },
              { header: 'Completed', render: (m) => m.completedAt ? <>{dt(m.completedAt)}<div className="small text-muted">{money(m.cost)} · {m.notes}</div></> : '—' },
              { header: '', render: (m) => (
                <div className="d-flex gap-1">
                  {m.status === 'SCHEDULED' && <Button size="sm" variant="outline-warning" onClick={() => act(() => maintenanceApi.start(m.id), 'Vehicle is now under maintenance')}>Start service</Button>}
                  {m.status !== 'COMPLETED' && <Button size="sm" variant="success" onClick={() => setDone(m)}>Complete</Button>}
                </div>) },
            ]} />
          </>
        );
      }}</Async>
      <FormModal show={sched} title="Schedule service" onClose={() => setSched(false)} onSubmit={schedule}
        fields={[{ name: 'vehicleId', label: 'Vehicle', type: 'select', required: true, options: (vehicles.data || []).map((v) => ({ value: v.id, label: `${v.make} ${v.model} - ${v.plateNumber}` })) },
          { name: 'description', label: 'Service description', required: true }, { name: 'dueDate', label: 'Due date', type: 'date', help: 'Schedule by date, by kilometres, or both' },
          { name: 'dueKm', label: 'Due at odometer (km)', type: 'number' }]} />
      <FormModal show={!!done} title={`Complete: ${done?.description}`} onClose={() => setDone(null)} onSubmit={complete} submitLabel="Mark completed"
        fields={[{ name: 'cost', label: 'Cost (Rs)', type: 'number' }, { name: 'notes', label: 'Notes', type: 'textarea' }]} />
    </>
  );
}
