import client from './client';
const d = (r) => r.data;
export const feedbackApi = {
  rate: (b) => client.post('/feedback', b).then(d),
  all: () => client.get('/feedback').then(d),
  complaints: () => client.get('/complaints').then(d),
  fileComplaint: (b) => client.post('/complaints', b).then(d),
  resolve: (id, resolution) => client.post(`/complaints/${id}/resolve`, { resolution }).then(d),
};
