import { apiRequest } from './httpClient';

export const createDoctor = (request) => apiRequest('/doctors', { method: 'POST', body: JSON.stringify(request) });
export const getCurrentDoctor = (token, signal) => apiRequest('/doctors/me', { token, signal });
export const getDoctor = (id, token, signal) => apiRequest(`/doctors/${encodeURIComponent(id)}`, { token, signal });
export const updateMyDoctor = (request, token) => apiRequest('/doctors/me', { method: 'PUT', token, body: JSON.stringify(request) });
