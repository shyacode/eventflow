import { api, crud } from './api';

export const attendeeService = {
  ...crud('/attendees'),
  getEvents: (id) => api.get(`/attendees/${id}/events`).then((r) => r.data),
};
