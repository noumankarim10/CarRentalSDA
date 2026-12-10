import { Alert, Button, Col, Row } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import { dashboardApi } from '../../api/dashboardApi';
import useFetch from '../../hooks/useFetch';
import { Async, PageHeader, StatCard } from '../../components/Ui';
import { useAuth } from '../../context/AuthContext';
import { money } from '../../utils/format';

export default function CustomerDashboard() {
  const { user } = useAuth();
  const state = useFetch(dashboardApi.get);
  return (
    <>
      <PageHeader title={`Welcome, ${user.fullName}`}><Button as={Link} to="/customer/search">Find a car</Button></PageHeader>
      <Async state={state}>{(d) => (
        <>
          {d.blacklisted && <Alert variant="danger">Your account is blacklisted - you cannot make new bookings. Please visit a branch.</Alert>}
          {!d.verified && <Alert variant="warning">Self-drive needs approved CNIC + driving licence. <Link to="/customer/verify">Upload your documents</Link>. You can still book with a driver.</Alert>}
          <Row className="g-3">
            <Col xs={6} md={3}><StatCard label="Upcoming" value={d.upcomingBookings} /></Col>
            <Col xs={6} md={3}><StatCard label="Active rentals" value={d.activeRentals} variant="success" /></Col>
            <Col xs={6} md={3}><StatCard label="Completed" value={d.completedRentals} variant="secondary" /></Col>
            <Col xs={6} md={3}><StatCard label="Total spent" value={money(d.totalSpent)} variant="dark" /></Col>
          </Row>
        </>
      )}</Async>
    </>
  );
}
