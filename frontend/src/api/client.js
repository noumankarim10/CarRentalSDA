import axios from 'axios';

const client = axios.create({ baseURL: '/api' });

export const tokens = {
  get access() { return localStorage.getItem('accessToken'); },
  get refresh() { return localStorage.getItem('refreshToken'); },
  set(a, r) { localStorage.setItem('accessToken', a); localStorage.setItem('refreshToken', r); },
  clear() { localStorage.removeItem('accessToken'); localStorage.removeItem('refreshToken'); },
};

export const errMsg = (e) => e?.response?.data?.error || e?.message || 'Something went wrong';

// attach the JWT to every request
client.interceptors.request.use((cfg) => {
  if (tokens.access) cfg.headers.Authorization = `Bearer ${tokens.access}`;
  return cfg;
});

let refreshing = null;
// on 401: try one refresh-token rotation, otherwise clear the session and go to /login
client.interceptors.response.use(
  (r) => r,
  async (error) => {
    const cfg = error.config || {};
    const isAuthCall = (cfg.url || '').startsWith('/auth/');
    if (error.response?.status === 401 && !isAuthCall) {
      if (tokens.refresh && !cfg._retry) {
        cfg._retry = true;
        try {
          refreshing = refreshing || axios.post('/api/auth/refresh', { refreshToken: tokens.refresh });
          const { data } = await refreshing;
          refreshing = null;
          tokens.set(data.accessToken, data.refreshToken);
          cfg.headers.Authorization = `Bearer ${data.accessToken}`;
          return client(cfg);
        } catch (e) { refreshing = null; }
      }
      tokens.clear();
      if (window.location.pathname !== '/login') window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default client;
