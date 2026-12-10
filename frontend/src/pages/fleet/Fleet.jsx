import { useState } from 'react';
import { Button } from 'react-bootstrap';
import { adminApi } from '../../api/adminApi';
import { fleetApi } from '../../api/fleetApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import FormModal from '../../components/FormModal';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { money } from '../../utils/format';

export default function Fleet() {
  const state = useFetch(adminApi.vehicles);
  const branches = useFetch(fleetApi.branches);
  const categories = useFetch(fleetApi.categories);
  const toast = useToast();
  const [edit, setEdit] = useState(null);   // {} = new

  const fields = [
    { name: 'make', label: 'Make', required: true }, { name: 'model', label: 'Model', required: true },
    { name: 'plateNumber', label: 'Plate number', required: true }, { name: 'modelYear', label: 'Year', type: 'number' }, { name: 'color', label: 'Colour' },
    { name: 'transmission', label: 'Transmission', type: 'select', required: true, options: [{ value: 'AUTOMATIC', label: 'Automatic' }, { value: 'MANUAL', label: 'Manual' }] },
    { name: 'categoryId', label: 'Category', type: 'select', required: true, options: (categories.data || []).map((c) => ({ value: c.id, label: `${c.name} (${money(c.dailyRate)})` })) },
    { name: 'branchId', label: 'Branch', type: 'select', required: true, options: (branches.data || []).map((b) => ({ value: b.id, label: `${b.name}` })) },
    { name: 'dailyRate', label: 'Daily rate override (blank = category rate)', type: 'number' },
    { name: 'odometerKm', label: 'Odometer (km)', type: 'number' }, { name: 'serviceIntervalKm', label: 'Service interval (km)', type: 'number' },
    { name: 'photoUrl', label: 'Photo URL (or use the Photo button after saving)' },
  ];
  const num = (x) => (x === '' || x == null ? null : Number(x));
  const save = async (v) => {
    const body = { ...v, categoryId: Number(v.categoryId), branchId: Number(v.branchId), modelYear: num(v.modelYear), dailyRate: num(v.dailyRate), odometerKm: num(v.odometerKm), serviceIntervalKm: num(v.serviceIntervalKm) };
    delete body.id; delete body.status; delete body.available;
    await (edit.id ? adminApi.updateVehicle(edit.id, body) : adminApi.createVehicle(body));
    toast(edit.id ? 'Vehicle updated' : 'Vehicle added'); setEdit(null); state.reload();
  };
  const remove = async (v) => { if (!window.confirm(`Remove ${v.make} ${v.model} (${v.plateNumber})?`)) return; try { await adminApi.deleteVehicle(v.id); toast('Vehicle removed'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };
  const photo = async (v, file) => { if (!file) return; try { await adminApi.uploadVehiclePhoto(v.id, file); toast('Photo uploaded'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };

  return (
    <>
      <PageHeader title="Fleet management"><Button onClick={() => setEdit({ transmission: 'AUTOMATIC' })}>+ Add vehicle</Button></PageHeader>
      <p className="small text-muted">Status (Available / Booked / Rented / Under Maintenance) is set automatically from bookings and maintenance - it cannot be edited by hand.</p>
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} columns={[
          { header: 'Photo', render: (v) => v.photoUrl ? <img src={v.photoUrl} alt="" style={{ width: 64, height: 40, objectFit: 'cover' }} /> : '🚗' },
          { header: 'Vehicle', render: (v) => <>{v.make} {v.model}<div className="small text-muted">{v.plateNumber} · {v.modelYear} · {v.color}</div></> },
          { header: 'Category', render: (v) => v.categoryName }, { header: 'Branch', render: (v) => v.branchName },
          { header: 'Trans.', render: (v) => v.transmission }, { header: 'Rate/day', render: (v) => money(v.dailyRate) },
          { header: 'Odometer', render: (v) => `${v.odometerKm.toLocaleString()} km` }, { header: 'Status', render: (v) => <StatusBadge value={v.status} /> },
          { header: 'Actions', render: (v) => (
            <div className="d-flex gap-1 flex-wrap">
              <Button size="sm" variant="outline-primary" onClick={() => setEdit({ ...v })}>Edit</Button>
              <label className="btn btn-sm btn-outline-secondary mb-0">Photo<input type="file" hidden accept="image/*" onChange={(e) => photo(v, e.target.files[0])} /></label>
              <Button size="sm" variant="outline-danger" onClick={() => remove(v)}>Remove</Button>
            </div>) },
        ]} />
      )}</Async>
      <FormModal show={!!edit} title={edit?.id ? 'Edit vehicle' : 'Add vehicle'} fields={fields} initial={edit || {}} onClose={() => setEdit(null)} onSubmit={save} />
    </>
  );
}
