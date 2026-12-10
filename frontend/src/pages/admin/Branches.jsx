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

export default function Branches() {
  const state = useFetch(fleetApi.branches);
  const toast = useToast();
  const [edit, setEdit] = useState(null);
  const save = async (v) => {
    const body = { name: v.name, city: v.city, address: v.address, phone: v.phone };
    await (edit.id ? adminApi.updateBranch(edit.id, body) : adminApi.createBranch(body));
    toast('Branch saved'); setEdit(null); state.reload();
  };
  const remove = async (b) => { if (!window.confirm(`Remove branch ${b.name}?`)) return; try { await adminApi.deleteBranch(b.id); toast('Branch removed'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };
  return (
    <>
      <PageHeader title="Branches"><Button onClick={() => setEdit({})}>+ Add branch</Button></PageHeader>
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} columns={[
          { header: 'Name', render: (b) => b.name }, { header: 'City', render: (b) => b.city }, { header: 'Address', render: (b) => b.address }, { header: 'Phone', render: (b) => b.phone },
          { header: '', render: (b) => <div className="d-flex gap-1"><Button size="sm" variant="outline-primary" onClick={() => setEdit(b)}>Edit</Button><Button size="sm" variant="outline-danger" onClick={() => remove(b)}>Remove</Button></div> },
        ]} />
      )}</Async>
      <FormModal show={!!edit} title={edit?.id ? 'Edit branch' : 'Add branch'} initial={edit || {}} onClose={() => setEdit(null)} onSubmit={save}
        fields={[{ name: 'name', label: 'Name', required: true }, { name: 'city', label: 'City', required: true }, { name: 'address', label: 'Address' }, { name: 'phone', label: 'Phone' }]} />
    </>
  );
}
