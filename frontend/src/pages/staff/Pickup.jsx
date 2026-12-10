import { useState } from 'react';
import { Alert, Button } from 'react-bootstrap';
import { bookingApi } from '../../api/bookingApi';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import AppModal from '../../components/Modal';
import InspectionForm from '../../components/InspectionForm';
import { Async, PageHeader } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { dt } from '../../utils/format';

export default function Pickup() {
  const state = useFetch(() => bookingApi.all('CONFIRMED'));
  const toast = useToast();
  const [sel, setSel] = useState(null);
  return (
    <>
      <PageHeader title="Vehicle pickup" />
      <Alert variant="info" className="small">Select a confirmed booking. The customer must have accepted the digital agreement (and a driver must be assigned for with-driver bookings).</Alert>
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} empty="No confirmed bookings awaiting pickup." columns={[
          { header: '#', render: (b) => b.id }, { header: 'Customer', render: (b) => b.customerName },
          { header: 'Vehicle', render: (b) => `${b.vehicleLabel} (${b.plateNumber})` }, { header: 'Pickup', render: (b) => dt(b.startDate) },
          { header: 'Agreement', render: (b) => b.agreementAccepted ? <span className="text-success">✔ {dt(b.agreementAcceptedAt)}</span> : <span className="text-danger">Not accepted</span> },
          { header: 'Driver', render: (b) => b.withDriver ? (b.driverName || <span className="text-danger">Unassigned</span>) : 'Self-drive' },
          { header: '', render: (b) => <Button size="sm" onClick={() => setSel(b)}>Record pickup</Button> },
        ]} />
      )}</Async>
      <AppModal show={!!sel} onClose={() => setSel(null)} title="Pickup inspection">
        {sel && <InspectionForm booking={sel} mode="pickup" onDone={() => { toast('Pickup recorded - rental is now active'); setSel(null); state.reload(); }} />}
      </AppModal>
    </>
  );
}
