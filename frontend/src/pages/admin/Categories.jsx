import { useState } from 'react';
import { Button } from 'react-bootstrap';
import { adminApi } from '../../api/adminApi';
import { fleetApi } from '../../api/fleetApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import FormModal from '../../components/FormModal';
import { Async, PageHeader } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { money } from '../../utils/format';

export default function Categories() {
  const state = useFetch(fleetApi.categories);
  const rates = useFetch(fleetApi.rates);
  const toast = useToast();
  const [edit, setEdit] = useState(null);
  const save = async (v) => {
    const body = { name: v.name, description: v.description, dailyRate: Number(v.dailyRate) };
    await (edit.id ? adminApi.updateCategory(edit.id, body) : adminApi.createCategory(body));
    toast('Category saved'); setEdit(null); state.reload();
  };
  const remove = async (c) => { if (!window.confirm(`Delete category ${c.name}?`)) return; try { await adminApi.deleteCategory(c.id); toast('Category deleted'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };
  const r = rates.data;
  return (
    <>
      <PageHeader title="Vehicle categories & rental rates"><Button onClick={() => setEdit({})}>+ Add category</Button></PageHeader>
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} columns={[
          { header: 'Category', render: (c) => c.name }, { header: 'Description', render: (c) => c.description }, { header: 'Daily rate', render: (c) => money(c.dailyRate) },
          { header: '', render: (c) => <div className="d-flex gap-1"><Button size="sm" variant="outline-primary" onClick={() => setEdit(c)}>Edit</Button><Button size="sm" variant="outline-danger" onClick={() => remove(c)}>Delete</Button></div> },
        ]} />
      )}</Async>
      {r && <p className="small text-muted mt-3">Other billing rules (set in application.yml): driver {money(r.driverPerDay)}/day · late {money(r.lateFinePerHour)}/h · fuel {money(r.fuelPerTenPercent)} per 10% · extra km {money(r.extraKmRate)} ({r.freeKmPerDay} km/day free) · damage {money(r.damageFlat)} · other-branch return {money(r.differentBranchFee)} · deposit {Number(r.depositRate) * 100}% of rent.</p>}
      <FormModal show={!!edit} title={edit?.id ? 'Edit category' : 'Add category'} initial={edit || {}} onClose={() => setEdit(null)} onSubmit={save}
        fields={[{ name: 'name', label: 'Name', required: true }, { name: 'description', label: 'Description' }, { name: 'dailyRate', label: 'Daily rate (Rs)', type: 'number', required: true }]} />
    </>
  );
}
