import axios from 'axios';

// export const API_BASE_URL = process.env.API_BASE_URL || 'http://localhost:8080/api';
export const API_BASE_URL=process.env.API_BASE_URL || 'http://localhost:8081/api'

export const api = axios.create({ baseURL: API_BASE_URL, timeout: 15000 });

/** Turns any Axios failure into { message, status, validationErrors }. */
export function toApiError(error) {
  const data = error?.response?.data;
  return {
    status: error?.response?.status ?? 0,
    message: data?.message
      || (error?.response ? `Request failed (${error.response.status})` : 'Cannot reach the EventFlow API. Is the backend running?'),
    validationErrors: data?.validationErrors || {},
  };
}

api.interceptors.response.use((response) => response, (error) => Promise.reject(toApiError(error)));

/** Drops empty values so they are not sent as query parameters. */
export const clean = (params = {}) =>
  Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined));

export function crud(path) {
  return {
    getAll: () => api.get(path).then((r) => r.data),
    getPage: (params) => api.get(`${path}/page`, { params: clean(params) }).then((r) => r.data),
    getById: (id) => api.get(`${path}/${id}`).then((r) => r.data),
    create: (body) => api.post(path, body).then((r) => r.data),
    update: (id, body) => api.put(`${path}/${id}`, body).then((r) => r.data),
    remove: (id) => api.delete(`${path}/${id}`),
  };
}
