import client from './client';
export const notificationApi = {
  list: () => client.get('/notifications').then((r) => r.data),
  read: (id) => client.post(`/notifications/${id}/read`).then((r) => r.data),
};
