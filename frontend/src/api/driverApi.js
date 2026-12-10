import client from './client';
const d = (r) => r.data;
export const driverApi = {
  available: (params) => client.get('/drivers/available', { params }).then(d),
  assign: (bookingId, driverId) => client.post('/drivers/assign', { bookingId, driverId }).then(d),
  trips: () => client.get('/drivers/trips').then(d),
  setAvailability: (available) => client.post('/drivers/availability', { available }).then(d),
};
