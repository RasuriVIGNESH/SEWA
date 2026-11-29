import { ApiError, apiRequest } from './httpClient';

export async function getLatestVitals(patientId, token, signal) {
  try { return await apiRequest(`/patients/${encodeURIComponent(patientId)}/vitals/latest`, { token, signal }); }
  catch (error) { if (error instanceof ApiError && error.status === 404) return null; throw error; }
}
export const getRecentVitals = (patientId, token, signal) => apiRequest(`/patients/${encodeURIComponent(patientId)}/vitals`, { token, signal });
