import client from './client';
export const fleetApi = {
  branches: () => client.get('/branches').then((r) => r.data),
  categories: () => client.get('/categories').then((r) => r.data),
  rates: () => client.get('/billing/rates').then((r) => r.data),
  search: (params) => client.get('/vehicles', { params }).then((r) => r.data),
  get: (id, params) => client.get(`/vehicles/${id}`, { params }).then((r) => r.data),
};
