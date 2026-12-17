import { api, crud } from './api';

export const venueService = {
  ...crud('/venues'),
  getEvents: (id) => api.get(`/venues/${id}/events`).then((r) => r.data),
};
