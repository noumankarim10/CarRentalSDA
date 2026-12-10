import { Col, Row } from 'react-bootstrap';
import { dashboardApi } from '../../api/dashboardApi';
import useFetch from '../../hooks/useFetch';
import { Async, PageHeader, StatCard } from '../../components/Ui';

export default function StaffDashboard() {
  const state = useFetch(dashboardApi.get);
  return (
    <>
      <PageHeader title="Branch staff dashboard" />
      <Async state={state}>{(d) => (
        <Row className="g-3">
          <Col xs={6} md={3}><StatCard label="Pending verifications" value={d.pendingVerifications} variant="warning" /></Col>
          <Col xs={6} md={3}><StatCard label="Pickups today" value={d.pickupsToday} /></Col>
          <Col xs={6} md={3}><StatCard label="Returns due today" value={d.returnsDueToday} /></Col>
          <Col xs={6} md={3}><StatCard label="Active rentals" value={d.activeRentals} variant="success" /></Col>
          <Col xs={6} md={3}><StatCard label="Late rentals" value={d.lateRentals} variant="danger" /></Col>
          <Col xs={6} md={3}><StatCard label="Upcoming bookings" value={d.upcomingBookings} /></Col>
          <Col xs={6} md={3}><StatCard label="Open complaints" value={d.openComplaints} variant="danger" /></Col>
        </Row>
      )}</Async>
    </>
  );
}
