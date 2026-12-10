import { Button, Table } from 'react-bootstrap';
import { bookingApi } from '../api/bookingApi';
import { dt, money, saveBlob } from '../utils/format';

/** Printable invoice (window.print uses the print CSS) with PDF download from the backend. */
export default function Invoice({ inv }) {
  const download = async () => saveBlob(await bookingApi.invoicePdf(inv.bookingId), `${inv.invoiceNumber}.pdf`);
  return (
    <div>
      <div className="invoice">
        <div className="d-flex justify-content-between flex-wrap">
          <div><h4 className="mb-0">DriveEasy Rentals</h4><small className="text-muted">Invoice {inv.invoiceNumber} · Booking #{inv.bookingId}</small></div>
          <div className="text-end small">Issued: {dt(inv.issuedAt)}<br />Customer: {inv.customerName}<br />{inv.customerEmail}</div>
        </div>
        <hr />
        <div className="small mb-3">
          <strong>{inv.vehicle}</strong> ({inv.plateNumber})<br />
          {dt(inv.startDate)} → {dt(inv.endDate)} · returned {dt(inv.returnedAt)}<br />
          Pickup: {inv.pickupBranch} · Return: {inv.returnBranch}
        </div>
        <div className="table-responsive">
          <Table size="sm">
            <thead><tr><th>Item</th><th>Description</th><th className="text-end">Qty</th><th className="text-end">Unit</th><th className="text-end">Amount</th></tr></thead>
            <tbody>
              {inv.lines.map((l, i) => (
                <tr key={i}><td>{l.label}</td><td>{l.description}</td><td className="text-end">{Number(l.quantity)}</td><td className="text-end">{money(l.unitPrice)}</td><td className="text-end">{money(l.amount)}</td></tr>
              ))}
            </tbody>
            <tfoot>
              <tr><th colSpan={4} className="text-end">Total</th><th className="text-end">{money(inv.total)}</th></tr>
              <tr><td colSpan={4} className="text-end">Deposit paid</td><td className="text-end">− {money(inv.depositPaid)}</td></tr>
              <tr className={inv.refund ? 'table-success' : 'table-warning'}>
                <th colSpan={4} className="text-end">{inv.refund ? 'Refund due' : 'Balance due'}</th>
                <th className="text-end">{money(inv.refund ? inv.refundDue : inv.balanceDue)}</th>
              </tr>
            </tfoot>
          </Table>
        </div>
      </div>
      <div className="d-flex gap-2 mt-2 no-print">
        <Button onClick={() => window.print()}>🖨 Print</Button>
        <Button variant="outline-primary" onClick={download}>⬇ Download PDF</Button>
      </div>
    </div>
  );
}
