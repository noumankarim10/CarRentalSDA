import { useState } from 'react';
import { Button } from 'react-bootstrap';
import { bookingApi } from '../../api/bookingApi';
import { fleetApi } from '../../api/fleetApi';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import AppModal from '../../components/Modal';
import Invoice from '../../components/Invoice';
import InspectionForm from '../../components/InspectionForm';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { dt } from '../../utils/format';

export default function ReturnAndBill() {
  const state = useFetch(() => bookingApi.all('ACTIVE'));
  const branches = useFetch(fleetApi.branches);
  const toast = useToast();
  const [sel, setSel] = useState(null);
  const [invoice, setInvoice] = useState(null);
  return (
    <>
      <PageHeader title="Return & billing" />
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} empty="No vehicles are currently rented out." columns={[
          { header: '#', render: (b) => b.id }, { header: 'Customer', render: (b) => b.customerName },
          { header: 'Vehicle', render: (b) => `${b.vehicleLabel} (${b.plateNumber})` }, { header: 'Picked up', render: (b) => dt(b.pickedUpAt) },
          { header: 'Due back', render: (b) => <>{dt(b.endDate)} {b.late && <StatusBadge value="LATE" />}</> },
          { header: '', render: (b) => <Button size="sm" onClick={() => setSel(b)}>Record return</Button> },
        ]} />
      )}</Async>
      <AppModal show={!!sel} onClose={() => setSel(null)} title="Return inspection" size="lg">
        {sel && <InspectionForm booking={sel} mode="return" branches={branches.data || []}
          onDone={(inv) => { toast('Return recorded - bill generated'); setSel(null); setInvoice(inv); state.reload(); }} />}
      </AppModal>
      <AppModal show={!!invoice} onClose={() => setInvoice(null)} title="Invoice" size="lg">{invoice && <Invoice inv={invoice} />}</AppModal>
    </>
  );
}
