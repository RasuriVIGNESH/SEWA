const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:4354/api').replace(/\/$/, '');

export class ApiError extends Error {
  constructor({ status = 0, code = 'NETWORK_ERROR', message = 'The service is unavailable.', fieldErrors = {}, correlationId = '' } = {}) {
    super(message); this.name = 'ApiError'; this.status = status; this.code = code; this.fieldErrors = fieldErrors || {}; this.correlationId = correlationId || '';
  }
}
function safeMessage(status) { return ({ 400: 'Please check the submitted information.', 401: 'Your session has expired. Please sign in again.', 403: 'You do not have permission to perform this action.', 404: 'The requested resource was not found.', 409: 'The data changed or conflicts with another record. Please refresh and try again.', 500: 'The backend could not complete this request. Please try again later.', 503: 'The service is temporarily unavailable. Please try again later.' })[status] || 'The request could not be completed.'; }
async function decode(response) { if (response.status === 204) return null; const text = await response.text(); if (!text) return null; try { return JSON.parse(text); } catch { return null; } }
export async function apiRequest(path, { token, signal, ...options } = {}) {
  const headers = new Headers(options.headers || {}); headers.set('Accept', 'application/json');
  if (options.body != null && !(options.body instanceof FormData)) headers.set('Content-Type', 'application/json');
  if (token) headers.set('Authorization', `Bearer ${token}`);
  let response;
  try { response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers, signal }); } catch (error) { if (error?.name === 'AbortError') throw error; throw new ApiError({ message: 'Cannot reach the SEWA backend. Check the API URL and network connection.' }); }
  const body = await decode(response);
  if (response.status === 401) window.dispatchEvent(new Event('sewa:unauthorized'));
  if (!response.ok) throw new ApiError({ status: response.status, code: body?.code || `HTTP_${response.status}`, message: body?.message || safeMessage(response.status), fieldErrors: body?.fieldErrors || body?.errors || {}, correlationId: body?.correlationId || response.headers.get('X-Correlation-Id') || '' });
  return body;
}
export const apiBaseUrl = API_BASE_URL;
