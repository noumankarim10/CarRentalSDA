export const money = (v) => (v == null ? '—' : 'Rs ' + Number(v).toLocaleString('en-PK', { maximumFractionDigits: 2 }));
export const dt = (v) => (v ? new Date(v).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' }) : '—');
export const d = (v) => (v ? new Date(v).toLocaleDateString([], { dateStyle: 'medium' }) : '—');
const p = (n) => String(n).padStart(2, '0');
export const toLocalInput = (x) => `${x.getFullYear()}-${p(x.getMonth() + 1)}-${p(x.getDate())}T${p(x.getHours())}:${p(x.getMinutes())}`;
export const days = (start, end) => Math.max(1, Math.ceil((new Date(end) - new Date(start)) / 3600000 / 24));

export const STATUS_VARIANT = {
  CONFIRMED: 'primary', ACTIVE: 'success', COMPLETED: 'secondary', CANCELLED: 'danger',
  AVAILABLE: 'success', BOOKED: 'primary', RENTED: 'warning', MAINTENANCE: 'danger',
  PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', OPEN: 'warning', RESOLVED: 'success',
  SCHEDULED: 'primary', IN_PROGRESS: 'warning', NONE: 'secondary',
};

export function saveBlob(blob, name) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url; a.download = name; document.body.appendChild(a); a.click(); a.remove();
  URL.revokeObjectURL(url);
}
