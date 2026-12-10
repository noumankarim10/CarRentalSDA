import client from './client';
const d = (r) => r.data;
export const maintenanceApi = {
  list: (params) => client.get('/maintenance', { params }).then(d),
  schedule: (b) => client.post('/maintenance', b).then(d),
  start: (id) => client.post(`/maintenance/${id}/start`).then(d),
  complete: (id, b) => client.post(`/maintenance/${id}/complete`, b || {}).then(d),
};
