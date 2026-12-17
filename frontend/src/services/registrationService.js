import { api, clean } from './api';

export const registrationService = {
  getPage: (params) => api.get('/registrations', { params: clean(params) }).then((r) => r.data),
  getByEvent: (eventId, params) => api.get(`/registrations/event/${eventId}`, { params: clean(params) }).then((r) => r.data),
  register: (eventId, attendeeId) => api.post('/registrations', { eventId, attendeeId }).then((r) => r.data),
  cancel: (id) => api.patch(`/registrations/${id}/cancel`).then((r) => r.data),
  remove: (id) => api.delete(`/registrations/${id}`),
};
