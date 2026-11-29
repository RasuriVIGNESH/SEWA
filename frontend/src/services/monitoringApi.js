import { apiRequest } from './httpClient';

// Technical/demo scoring only. Use createAssessment for the normal persisted patient workflow.
export const scoreFeatures = (request, token) => apiRequest('/monitoring/score', { method: 'POST', token, body: JSON.stringify(request) });
