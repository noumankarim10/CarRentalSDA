import { driverApi } from '../../api/driverApi';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import { Async, PageHeader, StatusBadge } from '../../components/Ui';
import { dt } from '../../utils/format';

export default function MyTrips() {
  const state = useFetch(driverApi.trips);
  return (
    <>
      <PageHeader title="My assigned trips" />
      <Async state={state}>{(rows) => (
        <DataTable rows={rows} empty="No trips assigned yet." columns={[
          { header: 'Booking', render: (b) => `#${b.id}` }, { header: 'Customer', render: (b) => b.customerName },
          { header: 'Vehicle', render: (b) => `${b.vehicleLabel} (${b.plateNumber})` },
          { header: 'Pickup', render: (b) => <>{dt(b.startDate)}<div className="small text-muted">{b.pickupBranchName}</div></> },
          { header: 'Return', render: (b) => <>{dt(b.endDate)}<div className="small text-muted">{b.returnBranchName}</div></> },
          { header: 'Status', render: (b) => <StatusBadge value={b.status} /> },
        ]} />
      )}</Async>
    </>
  );
}
