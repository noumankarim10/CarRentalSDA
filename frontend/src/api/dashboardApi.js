import client from './client';
export const dashboardApi = {
  get: () => client.get('/dashboard').then((r) => r.data),
  revenueReport: (format) => client.get('/reports/revenue-per-branch', { params: { format }, responseType: 'blob' }).then((r) => r.data),
};
