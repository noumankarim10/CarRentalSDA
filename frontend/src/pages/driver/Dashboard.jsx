import { Button, Col, Row } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import { dashboardApi } from '../../api/dashboardApi';
import useFetch from '../../hooks/useFetch';
import { Async, PageHeader, StatCard } from '../../components/Ui';

export default function DriverDashboard() {
  const state = useFetch(dashboardApi.get);
  return (
    <>
      <PageHeader title="Driver dashboard"><Button as={Link} to="/driver/trips" variant="outline-primary">My trips</Button></PageHeader>
      <Async state={state}>{(d) => (
        <Row className="g-3">
          <Col xs={6} md={3}><StatCard label="Availability" value={d.available ? 'Available' : 'Off duty'} variant={d.available ? 'success' : 'secondary'} /></Col>
          <Col xs={6} md={3}><StatCard label="Upcoming trips" value={d.upcomingTrips} /></Col>
          <Col xs={6} md={3}><StatCard label="Active trips" value={d.activeTrips} variant="success" /></Col>
          <Col xs={6} md={3}><StatCard label="Completed" value={d.completedTrips} variant="secondary" /></Col>
        </Row>
      )}</Async>
    </>
  );
}
