import { apiRequest } from './httpClient';

export const admitEncounter = (patientId, token) => apiRequest(`/patients/${encodeURIComponent(patientId)}/encounters`, { method: 'POST', token });
export async function getActiveEncounter(patientId, token, signal) {
  try { return await apiRequest(`/patients/${encodeURIComponent(patientId)}/encounters/active`, { token, signal }); }
  catch (error) { if (error?.status === 404) return null; throw error; }
}
export const getEncounter = (encounterId, token, signal) => apiRequest(`/encounters/${encodeURIComponent(encounterId)}`, { token, signal });
export const dischargeEncounter = (encounterId, token) => apiRequest(`/encounters/${encodeURIComponent(encounterId)}/discharge`, { method: 'POST', token });
