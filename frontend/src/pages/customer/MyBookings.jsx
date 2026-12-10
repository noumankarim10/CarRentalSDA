import { useState } from 'react';
import { Alert, Button } from 'react-bootstrap';
import { bookingApi } from '../../api/bookingApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import AppModal from '../../components/Modal';
import Invoice from '../../components/Invoice';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { dt, money } from '../../utils/format';

export default function MyBookings() {
  const state = useFetch(bookingApi.mine);
  const toast = useToast();
  const [agree, setAgree] = useState(null);
  const [invoice, setInvoice] = useState(null);

  const run = async (fn, ok) => { try { await fn(); toast(ok); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); } };
  const cancel = (b) => window.confirm(`Cancel booking #${b.id}?`) && run(() => bookingApi.cancel(b.id), 'Booking cancelled');
  const accept = async () => { await run(() => bookingApi.acceptAgreement(agree.id), 'Agreement accepted'); setAgree(null); };
  const showInvoice = async (b) => { try { setInvoice(await bookingApi.invoice(b.id)); } catch (e) { toast(errMsg(e), 'danger'); } };

  return (
    <>
      <PageHeader title="My bookings" />
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} empty="You have no bookings yet." columns={[
          { header: '#', render: (b) => b.id },
          { header: 'Vehicle', render: (b) => <>{b.vehicleLabel}<div className="small text-muted">{b.plateNumber}</div></> },
          { header: 'Period', render: (b) => <span className="small">{dt(b.startDate)}<br />→ {dt(b.endDate)}</span> },
          { header: 'Branches', render: (b) => <span className="small">{b.pickupBranchName}{b.returnBranchId !== b.pickupBranchId && <> → {b.returnBranchName}</>}</span> },
          { header: 'Driver', render: (b) => b.withDriver ? (b.driverName || 'To be assigned') : 'Self-drive' },
          { header: 'Deposit', render: (b) => <>{money(b.depositAmount)}<div className="small text-muted">{b.paymentReference}</div></> },
          { header: 'Status', render: (b) => <><StatusBadge value={b.status} />{b.late && <span className="badge bg-danger ms-1">LATE</span>}</> },
          { header: 'Actions', render: (b) => (
            <div className="d-flex gap-1 flex-wrap">
              {b.status === 'CONFIRMED' && !b.agreementAccepted && <Button size="sm" variant="warning" onClick={() => setAgree(b)}>Accept agreement</Button>}
              {b.status === 'CONFIRMED' && b.agreementAccepted && <span className="small text-success">Agreement signed</span>}
              {b.status === 'CONFIRMED' && <Button size="sm" variant="outline-danger" onClick={() => cancel(b)}>Cancel</Button>}
              {b.status === 'COMPLETED' && <Button size="sm" variant="outline-primary" onClick={() => showInvoice(b)}>Invoice</Button>}
            </div>) },
        ]} />
      )}</Async>
      <AppModal show={!!agree} onClose={() => setAgree(null)} title="Digital rental agreement"
        footer={<><Button variant="secondary" onClick={() => setAgree(null)}>Close</Button><Button onClick={accept}>I accept</Button></>}>
        <p className="small">Booking #{agree?.id} · {agree?.vehicleLabel}</p>
        <ol className="small">
          <li>I will return the vehicle on time, with the fuel level recorded at pickup. Late returns are charged per hour; fuel shortfall is charged.</li>
          <li>200 km per day are free; extra kilometres are charged. Any new damage is charged as a flat fee.</li>
          <li>The security deposit is deducted from the final bill; any refund or balance is shown on the invoice.</li>
          <li>I hold a valid driving licence (self-drive) and will not let anyone else drive.</li>
        </ol>
        <Alert variant="secondary" className="small mb-0">Your acceptance is recorded with the date and time and your user account.</Alert>
      </AppModal>
      <AppModal show={!!invoice} onClose={() => setInvoice(null)} title="Invoice" size="lg">{invoice && <Invoice inv={invoice} />}</AppModal>
    </>
  );
}
