import client from './client';
const d = (r) => r.data;
export const inspectionApi = {
  pickup: (form) => client.post('/inspections/pickup', form).then(d),
  returnVehicle: (form) => client.post('/inspections/return', form).then(d),
};
