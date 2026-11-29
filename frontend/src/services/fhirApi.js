import { apiRequest } from './httpClient';

export const connectFhir = (token, signal) => apiRequest('/fhir/connect', { method: 'POST', token, signal });
export const syncFhirObservations = (token, signal) => apiRequest('/fhir/sync', { method: 'POST', token, signal });
export const getFhirStatus = (token, signal) => apiRequest('/fhir/status', { token, signal });
export const getPatientConnectivity = (token, signal) => apiRequest('/fhir/patients/status', { token, signal });

export function getFhirResultSummary(result) {
  if (!result) return { connected: false, error: null, patients: {}, observations: {}, importedObservations: 0, assessmentsCreated: 0, failedObservations: 0 };
  const patients = result?.patients || {};
  const observations = result?.observations || {};
  const error = result?.error || patients.error || observations.error || observations.message || null;
  const failedStatus = ['FAILED', 'ERROR'].includes(String(observations.status || '').toUpperCase());
  const connected = result?.connected ?? (result?.patients?.fhirReachable ?? (!error && !failedStatus));
  return {
    connected: Boolean(connected), error, patients, observations,
    importedObservations: Number(result.importedObservations ?? observations.imported ?? observations.synced ?? 0) || 0,
    assessmentsCreated: Number(result.assessmentsCreated ?? observations.assessmentsCreated ?? 0) || 0,
    failedObservations: Number(result.failedObservations ?? observations.failed ?? 0) || 0,
  };
}
