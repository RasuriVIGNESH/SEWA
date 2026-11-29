import { apiRequest } from './httpClient';

export function listPatients({ q = '', assignedDoctorId, page = 0, size = 20, sort = 'updatedAt,desc' } = {}, token, signal) {
  const params = new URLSearchParams({ page: String(page), size: String(size), sort });
  if (q.trim()) params.set('q', q.trim());
  if (assignedDoctorId != null && String(assignedDoctorId).trim()) params.set('assignedDoctorId', String(assignedDoctorId));
  return apiRequest(`/patients?${params.toString()}`, { token, signal });
}
export const getPatient = (id, token, signal) => apiRequest(`/patients/${encodeURIComponent(id)}`, { token, signal });
export const createPatient = (request, token) => apiRequest('/patients', { method: 'POST', token, body: JSON.stringify(request) });
export const updatePatient = (id, request, token) => apiRequest(`/patients/${encodeURIComponent(id)}`, { method: 'PUT', token, body: JSON.stringify(request) });
