import { Alert, Badge, Card, Spinner } from 'react-bootstrap';
import client from '../api/client';
import { STATUS_VARIANT } from '../utils/format';

export const StatusBadge = ({ value }) => <Badge bg={STATUS_VARIANT[value] || 'secondary'} text={value === 'PENDING' || value === 'OPEN' || value === 'IN_PROGRESS' || value === 'RENTED' ? 'dark' : undefined}>{value?.replace('_', ' ')}</Badge>;

export const StatCard = ({ label, value, variant = 'primary', sub }) => (
  <Card className="stat-card shadow-sm h-100 border-0">
    <Card.Body>
      <div className="text-muted small text-uppercase">{label}</div>
      <div className={`value text-${variant}`}>{value ?? '—'}</div>
      {sub && <div className="small text-muted">{sub}</div>}
    </Card.Body>
  </Card>
);

export const PageHeader = ({ title, children }) => (
  <div className="hero mb-4">
    <div className="hero-inner">
      <h1 className="hero-title">{title}</h1>
      <div className="hero-crumb">DRIVEEASY RENTALS › {String(title).toUpperCase()}</div>
      {children && <div className="hero-actions">{children}</div>}
    </div>
  </div>
);

/** Shows loading / error states around a useFetch result. */
export function Async({ state, children }) {
  if (state.loading && !state.data) return <div className="text-center py-5"><Spinner /></div>;
  if (state.error) return <Alert variant="danger">{state.error}</Alert>;
  return children(state.data);
}

/** Opens an authenticated upload (CNIC scan, inspection photo) in a new tab. */
export async function openSecure(url) {
  const res = await client.get(url.replace(/^\/api/, ''), { responseType: 'blob' });
  window.open(URL.createObjectURL(res.data), '_blank');
}
