import client from './client';
export const authApi = {
  login: (b) => client.post('/auth/login', b).then((r) => r.data),
  register: (b) => client.post('/auth/register', b).then((r) => r.data),
  logout: () => client.post('/auth/logout').then((r) => r.data),
  me: () => client.get('/auth/me').then((r) => r.data),
};
