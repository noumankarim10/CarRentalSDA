import { Alert, Col, Row } from 'react-bootstrap';
import { dashboardApi } from '../../api/dashboardApi';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import { Async, PageHeader, StatCard } from '../../components/Ui';
import { money } from '../../utils/format';

/** Shared by Admin and Fleet Manager. */
export default function ManagementDashboard() {
  const state = useFetch(dashboardApi.get);
  return (
    <>
      <PageHeader title="Dashboard" />
      <Async state={state}>{(d) => {
        const max = Math.max(1, ...d.revenuePerBranch.map((r) => Number(r.revenue)));
        return (
          <>
            <Row className="g-3 mb-3">
              <Col xs={6} md={3}><StatCard label="Total revenue" value={money(d.totalRevenue)} variant="success" /></Col>
              <Col xs={6} md={3}><StatCard label="Active rentals" value={d.activeRentals} /></Col>
              <Col xs={6} md={3}><StatCard label="Late rentals" value={d.lateRentals} variant="danger" /></Col>
              <Col xs={6} md={3}><StatCard label="Fleet usage" value={`${d.fleetUsagePercent}%`} sub={`${d.fleetSize} vehicles`} /></Col>
              <Col xs={6} md={3}><StatCard label="Pending maintenance" value={d.pendingMaintenance} variant="warning" /></Col>
              <Col xs={6} md={3}><StatCard label="Open complaints" value={d.openComplaints} variant="danger" /></Col>
              <Col xs={6} md={3}><StatCard label="Total bookings" value={d.totalBookings} variant="secondary" /></Col>
              <Col xs={6} md={3}><StatCard label="Avg. rating" value={Number(d.averageRating).toFixed(1)} variant="dark" /></Col>
            </Row>
            {d.dueMaintenance.length > 0 && <Alert variant="warning"><strong>Service due:</strong> {d.dueMaintenance.map((m) => `${m.vehicleLabel} (${m.description})`).join('; ')}</Alert>}
            <Row className="g-3">
              <Col lg={6}>
                <h5>Revenue per branch</h5>
                <div className="bg-white p-3 rounded shadow-sm">
                  {d.revenuePerBranch.length === 0 && <span className="text-muted">No completed rentals yet.</span>}
                  {d.revenuePerBranch.map((r) => (
                    <div key={r.branch} className="mb-2">
                      <div className="d-flex justify-content-between small"><span>{r.branch}</span><span>{money(r.revenue)} · {r.rentals} rentals</span></div>
                      <div className="bar-track"><div className="bar-fill" style={{ width: `${(Number(r.revenue) / max) * 100}%` }} /></div>
                    </div>
                  ))}
                </div>
              </Col>
              <Col lg={6}>
                <h5>Most rented vehicles</h5>
                <DataTable rows={d.mostRentedVehicles} columns={[{ header: 'Vehicle', render: (r) => r.vehicle }, { header: 'Rentals', render: (r) => r.rentals }]} />
                <h5 className="mt-3">Fleet by status</h5>
                <div className="d-flex flex-wrap gap-2">{Object.entries(d.vehiclesByStatus).map(([k, v]) => <span key={k} className="badge bg-secondary p-2">{k}: {v}</span>)}</div>
              </Col>
            </Row>
          </>
        );
      }}</Async>
    </>
  );
}
