import client from './client';
const d = (r) => r.data;
export const adminApi = {
  createBranch: (b) => client.post('/admin/branches', b).then(d),
  updateBranch: (id, b) => client.put(`/admin/branches/${id}`, b).then(d),
  deleteBranch: (id) => client.delete(`/admin/branches/${id}`).then(d),
  createCategory: (b) => client.post('/admin/categories', b).then(d),
  updateCategory: (id, b) => client.put(`/admin/categories/${id}`, b).then(d),
  deleteCategory: (id) => client.delete(`/admin/categories/${id}`).then(d),
  vehicles: () => client.get('/admin/vehicles').then(d),
  createVehicle: (b) => client.post('/admin/vehicles', b).then(d),
  updateVehicle: (id, b) => client.put(`/admin/vehicles/${id}`, b).then(d),
  deleteVehicle: (id) => client.delete(`/admin/vehicles/${id}`).then(d),
  uploadVehiclePhoto: (id, file) => { const f = new FormData(); f.append('file', file); return client.post(`/admin/vehicles/${id}/photo`, f).then(d); },
  users: () => client.get('/admin/users').then(d),
  createUser: (b) => client.post('/admin/users', b).then(d),
  updateUser: (id, b) => client.put(`/admin/users/${id}`, b).then(d),
};
