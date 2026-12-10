import client from './client';
const d = (r) => r.data;
export const verifyApi = {
  upload: (form) => client.post('/verify/upload', form).then(d),
  mine: () => client.get('/verify/my').then(d),
  pending: () => client.get('/verify/pending').then(d),
  customers: () => client.get('/verify/customers').then(d),
  approve: (id, note) => client.post(`/verify/${id}/approve`, { note }).then(d),
  reject: (id, note) => client.post(`/verify/${id}/reject`, { note }).then(d),
  blacklist: (customerId, blacklisted, reason) => client.post('/verify/blacklist', { customerId, blacklisted, reason }).then(d),
};
