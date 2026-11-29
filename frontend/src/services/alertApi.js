import { apiRequest } from './httpClient';

export function listAlerts({ patientId, status, page = 0, size = 20 } = {}, token, signal) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (patientId != null) params.set('patientId', String(patientId));
  if (status) params.set('status', status);
  return apiRequest(`/alerts?${params.toString()}`, { token, signal });
}
export const getAlert = (id, token, signal) => apiRequest(`/alerts/${encodeURIComponent(id)}`, { token, signal });
export const acknowledgeAlert = (id, token) => apiRequest(`/alerts/${encodeURIComponent(id)}/acknowledge`, { method: 'POST', token });
export const resolveAlert = (id, request, token) => apiRequest(`/alerts/${encodeURIComponent(id)}/resolve`, { method: 'POST', token, body: JSON.stringify(request || {}) });
