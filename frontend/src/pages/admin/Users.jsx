import { useState } from 'react';
import { Badge, Button } from 'react-bootstrap';
import { adminApi } from '../../api/adminApi';
import { fleetApi } from '../../api/fleetApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import FormModal from '../../components/FormModal';
import { Async, PageHeader } from '../../components/Ui';
import { useToast } from '../../components/Toast';

const ROLES = ['CUSTOMER', 'STAFF', 'DRIVER', 'FLEET_MANAGER', 'ADMIN'];

export default function Users() {
  const state = useFetch(adminApi.users);
  const branches = useFetch(fleetApi.branches);
  const toast = useToast();
  const [create, setCreate] = useState(false);
  const [edit, setEdit] = useState(null);

  const save = async (v) => {
    await adminApi.createUser({ ...v, branchId: v.branchId ? Number(v.branchId) : null, dateOfBirth: v.dateOfBirth || null });
    toast('User created'); setCreate(false); state.reload();
  };
  const update = async (v) => { await adminApi.updateUser(edit.id, { fullName: v.fullName, phone: v.phone, branchId: v.branchId ? Number(v.branchId) : null }); toast('User updated'); setEdit(null); state.reload(); };
  const toggle = async (u) => { try { await adminApi.updateUser(u.id, { active: !u.active }); toast(u.active ? 'User deactivated' : 'User activated'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };
  const branchOpts = (branches.data || []).map((b) => ({ value: b.id, label: b.name }));

  return (
    <>
      <PageHeader title="User accounts"><Button onClick={() => setCreate(true)}>+ Add user</Button></PageHeader>
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} columns={[
          { header: 'Name', render: (u) => <>{u.fullName}<div className="small text-muted">{u.email}</div></> },
          { header: 'Role', render: (u) => <Badge bg="info">{u.role.replace('_', ' ')}</Badge> }, { header: 'Phone', render: (u) => u.phone },
          { header: 'Status', render: (u) => u.active ? <Badge bg="success">Active</Badge> : <Badge bg="secondary">Deactivated</Badge> },
          { header: '', render: (u) => <div className="d-flex gap-1"><Button size="sm" variant="outline-primary" onClick={() => setEdit(u)}>Edit</Button><Button size="sm" variant={u.active ? 'outline-danger' : 'outline-success'} onClick={() => toggle(u)}>{u.active ? 'Deactivate' : 'Activate'}</Button></div> },
        ]} />
      )}</Async>
      <FormModal show={create} title="Add user" onClose={() => setCreate(false)} onSubmit={save} initial={{ role: 'STAFF' }}
        fields={[{ name: 'fullName', label: 'Full name', required: true }, { name: 'email', label: 'Email', type: 'email', required: true }, { name: 'password', label: 'Password (min 6)', type: 'password', required: true },
          { name: 'role', label: 'Role', type: 'select', required: true, options: ROLES.map((r) => ({ value: r, label: r.replace('_', ' ') })) },
          { name: 'phone', label: 'Phone' }, { name: 'dateOfBirth', label: 'Date of birth', type: 'date' },
          { name: 'branchId', label: 'Branch (for branch staff)', type: 'select', options: branchOpts }, { name: 'driverLicenseNo', label: 'Driver licence no. (for drivers)' }]} />
      <FormModal show={!!edit} title={`Edit ${edit?.fullName}`} initial={edit || {}} onClose={() => setEdit(null)} onSubmit={update}
        fields={[{ name: 'fullName', label: 'Full name', required: true }, { name: 'phone', label: 'Phone' },
          ...(edit?.role === 'STAFF' ? [{ name: 'branchId', label: 'Branch', type: 'select', options: branchOpts }] : [])]} />
    </>
  );
}
