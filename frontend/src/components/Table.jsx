import { Table } from 'react-bootstrap';

/** columns: [{ header, render(row) }]. Wrapped so wide tables scroll sideways on phones. */
export default function DataTable({ columns, rows, empty = 'Nothing to show yet.' }) {
  return (
    <div className="table-responsive overflow-x-auto bg-white rounded shadow-sm">
      <Table hover className="mb-0 align-middle">
        <thead className="table-light"><tr>{columns.map((c) => <th key={c.header} className="text-nowrap">{c.header}</th>)}</tr></thead>
        <tbody>
          {(!rows || rows.length === 0) && <tr><td colSpan={columns.length} className="text-center text-muted py-4">{empty}</td></tr>}
          {rows?.map((r, i) => <tr key={r.id ?? i}>{columns.map((c) => <td key={c.header}>{c.render(r)}</td>)}</tr>)}
        </tbody>
      </Table>
    </div>
  );
}
