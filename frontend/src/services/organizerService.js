import { api, crud } from './api';

export const organizerService = {
  ...crud('/organizers'),
  getEvents: (id) => api.get(`/organizers/${id}/events`).then((r) => r.data),
};
