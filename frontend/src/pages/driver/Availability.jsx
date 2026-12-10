import { Card, Form } from 'react-bootstrap';
import { dashboardApi } from '../../api/dashboardApi';
import { driverApi } from '../../api/driverApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import { Async, PageHeader } from '../../components/Ui';
import { useToast } from '../../components/Toast';

export default function Availability() {
  const state = useFetch(dashboardApi.get);
  const toast = useToast();
  const toggle = async (value) => {
    try { await driverApi.setAvailability(value); toast(value ? 'You are now available' : 'You are now off duty'); state.reload(); } catch (e) { toast(errMsg(e), 'danger'); }
  };
  return (
    <>
      <PageHeader title="My availability" />
      <Async state={state}>{(d) => (
        <Card className="shadow-sm" style={{ maxWidth: 480 }}><Card.Body>
          <Form.Check type="switch" id="avail" className="fs-5" label={d.available ? 'Available for assignments' : 'Off duty'} checked={!!d.available} onChange={(e) => toggle(e.target.checked)} />
          <p className="text-muted small mt-3 mb-0">Branch staff can only assign trips to drivers who are switched on and have no overlapping trip.</p>
        </Card.Body></Card>
      )}</Async>
    </>
  );
}
