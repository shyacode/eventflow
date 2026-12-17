import { api, crud } from './api';

export const eventService = {
  ...crud('/events'),
  getCategories: () => api.get('/events/categories').then((r) => r.data),
};
export const analyticsService = {
  getDashboard: () => api.get('/analytics/dashboard').then((r) => r.data),
  getHealth: () => api.get('/health').then((r) => r.data),
};
