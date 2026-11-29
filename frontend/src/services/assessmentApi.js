import { ApiError, apiRequest } from './httpClient';

export const createAssessment = (patientId, request, token) => apiRequest(`/patients/${encodeURIComponent(patientId)}/assessments`, { method: 'POST', token, body: JSON.stringify(request) });
export async function getLatestAssessment(patientId, token, signal) {
  try { return await apiRequest(`/patients/${encodeURIComponent(patientId)}/assessments/latest`, { token, signal }); }
  catch (error) { if (error instanceof ApiError && error.status === 404) return null; throw error; }
}
export const getAssessmentHistory = (patientId, token, signal) => apiRequest(`/patients/${encodeURIComponent(patientId)}/assessments`, { token, signal });
