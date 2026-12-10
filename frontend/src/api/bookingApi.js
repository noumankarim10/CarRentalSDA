import client from './client';
const d = (r) => r.data;
export const bookingApi = {
  all: (status) => client.get('/bookings', { params: status ? { status } : {} }).then(d),
  mine: () => client.get('/bookings/my').then(d),
  create: (b) => client.post('/bookings', b).then(d),
  cancel: (id) => client.post(`/bookings/${id}/cancel`).then(d),
  acceptAgreement: (id) => client.post(`/bookings/${id}/accept-agreement`).then(d),
  invoice: (id) => client.get(`/bookings/${id}/invoice`).then(d),
  invoicePdf: (id) => client.get(`/bookings/${id}/invoice`, { params: { format: 'pdf' }, responseType: 'blob' }).then(d),
};
