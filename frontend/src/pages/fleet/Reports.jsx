import { Button } from 'react-bootstrap';
import { dashboardApi } from '../../api/dashboardApi';
import { errMsg } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import DataTable from '../../components/Table';
import { Async, PageHeader } from '../../components/Ui';
import { useToast } from '../../components/Toast';
import { money, saveBlob } from '../../utils/format';

export default function Reports() {
  const state = useFetch(dashboardApi.get);
  const toast = useToast();
  const exp = async (format) => { try { saveBlob(await dashboardApi.revenueReport(format), `revenue-per-branch.${format}`); } catch (e) { toast(errMsg(e), 'danger'); } };
  return (
    <>
      <PageHeader title="Reports - revenue per branch">
        <Button variant="outline-primary" onClick={() => exp('csv')}>⬇ CSV</Button>
        <Button variant="outline-primary" onClick={() => exp('pdf')}>⬇ PDF</Button>
      </PageHeader>
      <Async state={state}>{(dash) => (
        <DataTable rows={dash.revenuePerBranch} empty="No completed rentals yet." columns={[
          { header: 'Branch', render: (r) => r.branch }, { header: 'Completed rentals', render: (r) => r.rentals }, { header: 'Revenue', render: (r) => money(r.revenue) },
        ]} />
      )}</Async>
    </>
  );
}
